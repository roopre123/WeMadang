import { defineStore } from 'pinia'
import { createStompClient } from '@/api/stomp'

import type { Client } from '@stomp/stompjs'
import type { GameListMessage } from '@/types/overlay'
import type { SearchParams } from '@/api/games'

export const useControlSocketStore = defineStore('controlSocket', () => {
  let client: Client | null = null
  let lastState: GameListMessage | null = null

  // 통로 열기
  function connect() {
    if (client) return // 이미 열려 있으면 또 열지 않음 (통로 2개 방지)
    client = createStompClient()
    client.onConnect = () => publishLastState()
    client.activate() // 실제 연결 시작 → 101 → CONNECT → CONNECTED
  }

  // 통로 닫기
  function disconnect() {
    client?.deactivate() // 연결 끊고, 자동 재연결도 멈춤
    client = null // 다음 로그인 때 connect()가 다시 열 수 있게 비움
    lastState = null
  }

  // 게임 목록 상태 보내기
  // ※ 화면 값(소문자, 전체='')을 서버 값(대문자, 전체=null)으로 여기서만 바꿈. 개발-44에서 없앨 변환
  function sendGameList({ category, sort, keyword, page }: SearchParams) {
    lastState = {
      type: 'GAME_LIST',
      category: category === '' ? null : (category.toUpperCase() as GameListMessage['category']),
      sort: sort.toUpperCase() as GameListMessage['sort'],
      keyword: keyword === '' ? null : keyword,
      page,
    }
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

  return { connect, disconnect, sendGameList }
})
