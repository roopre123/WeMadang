<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'

import type { Client } from '@stomp/stompjs'
import { createStompClient } from '@/api/stomp'

import OverlayIdle from '@/components/overlay/OverlayIdle.vue'
import type { Game, GameCategory, GameSort } from '@/types/game'
import type { GameListMessage, GameReadyMessage, OverlayMessage } from '@/types/overlay'

import { fetchGame, fetchGames } from '@/api/games'
import OverlayGameSelect from '@/components/overlay/OverlayGameSelect.vue'
import OverlayGameReady from '@/components/overlay/OverlayGameReady.vue'

const key = String(useRoute().params.key)

const isObs = 'obsstudio' in window

const status = ref<'checking' | 'ok' | 'invalid'>('checking')
let retryTimer: ReturnType<typeof setTimeout> | undefined

let client: Client | undefined

const gameList = ref<{
  games: Game[]
  category: GameCategory | null
  sort: GameSort
  page: number
  totalPages: number
} | null>(null)

// 지금 그릴 게임 첫 화면의 게임. null은 게임 첫 화면이 아님
const readyGame = ref<Game | null>(null)

// 가장 최근에 시작한 화면의 요청 번호 늦은 예전 응답이 덮지않게
let latestRequest = 0

// 게임 목록 상태 → 같은 조건으로 목록을 불러와 그림
async function showGameList(state: GameListMessage) {
  const myRequest = ++latestRequest // 이 요청의 번호
  try {
    const result = await fetchGames(state)
    if (myRequest !== latestRequest) return // 기다리는 사이 더 새 요청이 왔으면 버림
    gameList.value = {
      games: result.games,
      category: state.category,
      sort: state.sort,
      page: state.page,
      totalPages: result.totalPages,
    }
    readyGame.value = null // 게임 첫 화면은 끔
  } catch (e) {
    console.error(e) // 못 불러오면 지금 화면 그대로
  }
}

// 게임 첫 화면 상태이면 게임의 정보를 불러오기
async function showGameReady(state: GameReadyMessage) {
  const myRequest = ++latestRequest
  try {
    const game = await fetchGame(String(state.gameId))

    if (myRequest !== latestRequest) return
    if (game === null) return

    readyGame.value = game
    gameList.value = null // 게임 목록 화면은 끈다
  } catch (e) {
    console.error(e)
  }
}

function showState(state: GameListMessage | GameReadyMessage) {
  if (state.type === 'GAME_LIST') showGameList(state)
  if (state.type === 'GAME_READY') showGameReady(state)
}

// 서버가 기억해 둔 지금 상태를 받아 와서 그림 (연결될 때마다 부름)
async function fetchState() {
  try {
    const res = await fetch('/api/overlay/' + encodeURIComponent(key))

    // 끊겨 있던 사이에 주소가 바뀐 경우 → KEY_CHANGED를 못 받았으니 여기서 처리
    if (res.status === 404) {
      status.value = 'invalid'
      client?.deactivate()
      return
    }
    if (!res.ok) return // 그 밖의 실패는 지금 화면 그대로

    // 응답 모양: { state: 게임 목록 상태 | null }
    const data: { state: GameListMessage | GameReadyMessage | null } = await res.json()

    // 기억된 상태가 있으면 그림. null이면(아직 조작 전, 서버 재시작) 빈 배경 그대로
    if (data.state) showState(data.state)
  } catch (e) {
    console.error(e)
  }
}

function connect() {
  client = createStompClient()

  client.onConnect = () => {
    client?.subscribe(
      '/topic/overlay/' + key,
      (message) => {
        const data = JSON.parse(message.body) as OverlayMessage

        // 주소가 변경되면 지금 연결은 더이상 쓸 수 없어져서 다 버림
        if (data.type === 'KEY_CHANGED') {
          status.value = 'invalid'
          client?.deactivate()
          return
        }

        // KEY_CHANGED가 아니면 상태에 맞는 게임 송출
        showState(data)
      },
      isObs ? { obs: 'true' } : {},
    )
    // 구독 한 이후 현재 상태 물어보기
    fetchState()
  }
  // 실제 연결 시작
  client.activate()
}

async function checkKey() {
  try {
    const res = await fetch('/api/overlay/' + encodeURIComponent(key))

    if (res.ok) {
      status.value = 'ok'
      connect()
      return
    }

    if (res.status === 404) {
      status.value = 'invalid'
      return
    }
  } catch {}

  // 5초 뒤 다시 확인
  retryTimer = setTimeout(checkKey, 5000)
}

onMounted(checkKey)

onBeforeUnmount(() => {
  clearTimeout(retryTimer)
  // 연결 끊고 다시 연결도 멈춤
  client?.deactivate()
})
</script>
<template>
  <OverlayGameReady v-if="status === 'ok' && readyGame" :game="readyGame" />
  <OverlayGameSelect v-else-if="status === 'ok' && gameList" v-bind="gameList" />
  <OverlayIdle v-else :invalid-key="status === 'invalid'" />
</template>
