package org.example.wemadang.overlay.dto;

/**
 * 서버가 표출 페이지로 보내는 메시지 한 건.
 * 내용이 필요한 종류(개발-27 게임 목록 등)가 생기면 그때 칸을 추가.
 *
 * @param type 메시지 종류. 표출 페이지는 이 값으로 할 일을 나눔
 */
public record OverlayMessage(OverlayMessageType type) {
}
