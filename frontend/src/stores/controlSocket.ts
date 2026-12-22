import { defineStore } from 'pinia'
import { createStompClient } from '@/api/stomp'

import type { Client } from '@stomp/stompjs'
import type { DelayMessage, GameListMessage, GameReadyMessage } from '@/types/overlay'
import type { SearchParams } from '@/types/game'
import { ref } from 'vue'

export const useControlSocketStore = defineStore('controlSocket', () => {
  let client: Client | null = null
  let lastState: GameListMessage | GameReadyMessage | null = null
  const obsConnected = ref(false)

  // 통로 열기
  function connect() {
    if (client) return // 이미 열려 있으면 또 열지 않음 (통로 2개 방지)
    client = createStompClient()
    client.onConnect = () => {
      client?.subscribe('/user/queue/obs-status', (message) => {
        const data: { connected: boolean } = JSON.parse(message.body)
        pushCount++
        obsConnected.value = data.connected
      })
      fetchObsStatus()
      publishLastState()
    }

    client.onWebSocketClose = () => {
      obsConnected.value = false
    }

    client.activate() // 실제 연결 시작 → 101 → CONNECT → CONNECTED
  }

  // 통로 닫기
  function disconnect() {
    client?.deactivate() // 연결 끊고, 자동 재연결도 멈춤
    client = null // 다음 로그인 때 connect()가 다시 열 수 있게 비움
    lastState = null
    obsConnected.value = false
  }

  // 게임 목록 상태 보내기 (화면 조건 그대로. 변환 없음)
  function sendGameList(params: SearchParams) {
    lastState = { type: 'GAME_LIST', ...params }
    publishLastState()
  }

  //  게임 첫 화면 상태 보내기
  function sendGameReady(gameId: number) {
    lastState = { type: 'GAME_READY', gameId }
    publishLastState()
  }

  // 기억해 둔 상태를 실제로 보냄
  function publishLastState() {
    if (!client?.connected || !lastState) return // 연결 전이면 안 보냄 → 연결되면 onConnect가 보냄
    client.publish({
      destination: '/app/overlay/state', // 서버 @MessageMapping("/overlay/state")
      body: JSON.stringify(lastState), // 통로로는 글자만 보낼 수 있어서 JSON 글자로 바꿈
    })
  }

  // [개발-43] 딜레이 보정 단계 보내기. 기억하지 않음 (지난 신호를 나중에 보내면 안 돼서 연결 전이면 버림)
  function sendDelay(
    type: DelayMessage['type'],
    values: number[] | null = null, // 결과일 때만
    result: number | null = null, // 결과일 때만
  ) {
    if (!client?.connected) return
    client.publish({
      destination: '/app/delay', // 서버 DelayController @MessageMapping("/delay")
      body: JSON.stringify({ type, values, result }),
    })
  }

  let pushCount = 0

  async function fetchObsStatus() {
    const countAtStart = pushCount
    try {
      const res = await fetch('/api/streamer/obs-status')
      if (!res.ok) return
      const data: { connected: boolean } = await res.json()

      if (countAtStart !== pushCount) return
      obsConnected.value = data.connected
    } catch (e) {
      console.error(e)
    }
  }

  return { connect, disconnect, sendGameList, sendGameReady, sendDelay, obsConnected }
})
