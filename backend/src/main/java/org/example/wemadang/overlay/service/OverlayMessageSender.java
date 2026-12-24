package org.example.wemadang.overlay.service;

import org.example.wemadang.overlay.dto.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
public class OverlayMessageSender {
    // 채널 주소 앞
    private static final String TOPIC = "/topic/overlay/";

    // 조작 화면 개인 주소
    private static final String OBS_STATUS = "/queue/obs-status";
    private static final String DELAY = "/queue/delay";


    private final SimpMessagingTemplate messagingTemplate;

    public OverlayMessageSender(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    // 오버레이 키 변경 발행
    public void sendKeyChanged(String key) {
        messagingTemplate.convertAndSend(TOPIC + key, new OverlayMessage(OverlayMessageType.KEY_CHANGED));
    }

    // 상태 변경값 발행
    public void sendState(String key, OverlayState state) {
        messagingTemplate.convertAndSend(TOPIC + key, state);
    }

    public void sendObsStatus(Long streamerId, boolean connected) {
        messagingTemplate.convertAndSendToUser(
                String.valueOf(streamerId),
                OBS_STATUS,
                new ObsStatusResponse(connected));
    }

    // 딜레이 보정 정보 전달
    public void sendDelay(String key, DelayMessage message) {
        messagingTemplate.convertAndSend(TOPIC + key, message);
    }

    // 딜레이 측정 시간 전송
    public void sendDelaySignalTime(Long streamerId, Double time) {
        messagingTemplate.convertAndSendToUser(
                String.valueOf(streamerId),
                DELAY,
                new DelaySeenResponse(time));
    }


    public void sendIdle(String key) {
        messagingTemplate.convertAndSend(TOPIC + key, new OverlayMessage(OverlayMessageType.IDLE));
    }
}
