package org.example.wemadang.overlay.dto;

/**
 * 서버가 표출 페이지(/topic/overlay/{키})로 보내는 메시지 종류.
 * JSON에는 이름 그대로 들어감 → { "type": "KEY_CHANGED" }
 * <p>※ 프론트 src/types/overlay.ts 의 OverlayMessage type 글자와 이름을 똑같이 맞출 것.
 * 한쪽만 바꾸면 메시지는 도착해도 표출 페이지가 알아보지 못함.
 */
public enum OverlayMessageType {

    /** 표출 키가 바뀜. 예전 키 채널로 보냄 → 표출 페이지는 "주소가 바뀌었어요" 안내 + 연결 끊기 */
    KEY_CHANGED,
    /** 게임 목록 화면 */
    GAME_LIST,
    /** 게임 상세 화면 -> 게임 진행 이전 단계 */
    GAME_READY,
    /** 딜레이 보정: 카운트다운 시작 (표출 페이지가 3 → 2 → 1을 스스로 셈) */
    DELAY_COUNTDOWN,
    /** 딜레이 보정: 회색 대기 박스 */
    DELAY_WAITING,
    /** 딜레이 보정: 주황 신호 박스 "지금!" */
    DELAY_SIGNAL,
    /** 딜레이 보정: 결과 (values, result) */
    DELAY_RESULT,
    /** 딜레이 보정 끝 → 측정 전 화면으로 */
    DELAY_END,
    /** 조작 화면이 끊긴 지 30초 → 빈 배경 */
    IDLE
}
