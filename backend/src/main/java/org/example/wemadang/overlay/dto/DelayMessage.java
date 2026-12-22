package org.example.wemadang.overlay.dto;

import java.util.List;

/**
 * 딜레이 보정 메시지. 조작 화면 → 서버(/app/delay) → 표출 페이지(/topic/overlay/{키}) 그대로 전달.
 *
 * @param type   DELAY_ 로 시작하는 종류만 받음
 * @param values 결과 단계의 3회 측정값 (초). 그 밖에는 null
 * @param result 결과 단계의 평균 (초). 그 밖에는 null
 */
public record DelayMessage(OverlayMessageType type,
                           List<Double> values,
                           Double result) {
}
