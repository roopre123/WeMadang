<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'

import type { Client } from '@stomp/stompjs'
import { createStompClient } from '@/api/stomp'

import OverlayIdle from '@/components/overlay/OverlayIdle.vue'
import type { Game } from '@/types/game'
import type { GameListMessage, OverlayMessage } from '@/types/overlay'

import { fetchGames } from '@/api/games'
import OverlayGameSelect from '@/components/overlay/OverlayGameSelect.vue'

const key = String(useRoute().params.key)
const status = ref<'checking' | 'ok' | 'invalid'>('checking')
let retryTimer: ReturnType<typeof setTimeout> | undefined

let client: Client | undefined

const gameList = ref<{
  games: Game[]
  category: string
  sort: string
  page: number
  totalPages: number
} | null>(null)

async function showGameList(state: GameListMessage) {
  const params = {
    category: state.category?.toLowerCase() ?? '', // null(전체) → ''
    sort: state.sort.toLowerCase(),
    keyword: state.keyword ?? '', // null(검색어 없음) → ''
    page: state.page,
  }
  try {
    const result = await fetchGames(params) // 조작 화면과 같은 API, 같은 조건
    gameList.value = { ...params, games: result.games, totalPages: result.totalPages }
  } catch (e) {
    console.error(e) // 못 불러오면 지금 화면 그대로 둠
  }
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
    const data: { state: GameListMessage | null } = await res.json()

    // 기억된 상태가 있으면 그림. null이면(아직 조작 전, 서버 재시작) 빈 배경 그대로
    if (data.state) showGameList(data.state)
  } catch (e) {
    console.error(e)
  }
}

function connect() {
  client = createStompClient()

  client.onConnect = () => {
    client?.subscribe('/topic/overlay/' + key, (message) => {
      const data = JSON.parse(message.body) as OverlayMessage

      // 주소가 변경되면 지금 연결은 더이상 쓸 수 없어져서 다 버림
      if (data.type === 'KEY_CHANGED') {
        status.value = 'invalid'
        client?.deactivate()
        return
      }
      if (data.type === 'GAME_LIST') {
        showGameList(data)
      }
    })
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
  <OverlayGameSelect v-if="status === 'ok' && gameList" v-bind="gameList" />
  <OverlayIdle v-else :invalid-key="status === 'invalid'" />
</template>
