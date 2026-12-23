package org.example.wemadang.overlay.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.wemadang.auth.LoginUser;
import org.example.wemadang.overlay.dto.DelayMessage;
import org.example.wemadang.overlay.dto.OverlayMessageType;
import org.example.wemadang.overlay.service.DelaySignalStore;
import org.example.wemadang.overlay.service.OverlayMessageSender;
import org.example.wemadang.streamer.service.StreamerService;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Controller
public class DelayController {

    private final StreamerService streamerService;
    private final OverlayMessageSender messageSender;
    private final DelaySignalStore delaySignalStore;

    public DelayController(StreamerService streamerService,
                           OverlayMessageSender messageSender,
                           DelaySignalStore delaySignalStore) {
        this.streamerService = streamerService;
        this.messageSender = messageSender;
        this.delaySignalStore = delaySignalStore;
    }

    private static final Set<OverlayMessageType> DELAY_LIST = EnumSet.of(
            OverlayMessageType.DELAY_SIGNAL, OverlayMessageType.DELAY_RESULT,
            OverlayMessageType.DELAY_END, OverlayMessageType.DELAY_COUNTDOWN,
            OverlayMessageType.DELAY_WAITING);

    @MessageMapping("/delay")
    public void receiveDelay(DelayMessage message,
                               @AuthenticationPrincipal LoginUser user) {

        if( !DELAY_LIST.contains(message.type()) ){
            log.warn("[DelayController.receiveDelay()] : 받을 수 없는 상태 type:{}, streamerId:{}",
                    message.type(), user.streamerId());
            return ;
        }

        switch (message.type()) {
            // 신호 : 시작 시각 기록
            case DELAY_SIGNAL -> delaySignalStore.save(user.streamerId());

            // 새 회차, 측정 끝 : 남은 시각 지우기
            case DELAY_COUNTDOWN, DELAY_END -> delaySignalStore.clear(user.streamerId());

            // 결과 : 숫자가 올바르지 않으면 보내지 않음
            case DELAY_RESULT -> {
                List<Double> values = message.values();
                Double result = message.result();

                boolean isValuesOk = values != null
                        && !values.isEmpty()
                        && values.size() <= 3
                        && values.stream().allMatch(v -> v != null && v >= 0.0 && v <= 15.0);

                boolean isResultOk = result != null && result >= 0.0 && result <= 15.0;

                if (!isValuesOk || !isResultOk) {
                    log.warn("[DelayController.receiveDelay()] 결과 값이 올바르지 않음 streamerId:{}", user.streamerId());
                    return;
                }
            }

            // 대기 : 할 일 없음
            default -> { }
        }

        String key = streamerService.findOverlayKey(user.streamerId());
        messageSender.sendDelay(key, message);
    }

    @MessageMapping("/delay/seen")
    public void receiveSeen(@AuthenticationPrincipal LoginUser user) {
        Double second = delaySignalStore.take(user.streamerId());
        messageSender.sendDelaySignalTime(user.streamerId(), second);
    }
}
