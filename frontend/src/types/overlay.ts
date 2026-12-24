import type { SearchParams } from '@/types/game'

/**
 * 서버가 표출 페이지(/topic/overlay/{키})로 보내는 메시지 모양.
 * type 글자로 종류를 나눔. 종류가 늘면 | 로 한 줄씩 이어 붙임.
 *
 * ※ 백엔드 overlay/dto/OverlayMessageType.java 의 enum 이름과 글자를 똑같이 맞출 것.
 *   한쪽만 바꾸면 메시지는 도착해도 표출 페이지가 알아보지 못함.
 */
export type OverlayMessage =
  /** 표출 키가 바뀜 → "주소가 바뀌었어요" 안내 + 연결 끊기 (OverlayPage) */
  { type: 'KEY_CHANGED' } | { type: 'IDLE' } | GameListMessage | GameReadyMessage | DelayMessage

/** 게임 목록 상태. 백엔드 overlay/dto/OverlayState.java 와 필드 이름, 값(대문자)을 똑같이 맞출 것 */
export type GameListMessage = { type: 'GAME_LIST' } & SearchParams

/** 게임 첫 화면 상태. 백엔드 OverlayState의 type, gameId와 맞출 것 */
export type GameReadyMessage = { type: 'GAME_READY'; gameId: number }

/** 딜레이 보정 단계. 백엔드 DelayMessage.java, OverlayMessageType의 DELAY_ 이름과 똑같이 맞출 것 */
export type DelayMessage = {
  type: 'DELAY_COUNTDOWN' | 'DELAY_WAITING' | 'DELAY_SIGNAL' | 'DELAY_RESULT' | 'DELAY_END'
  values: number[] | null
  result: number | null
}
