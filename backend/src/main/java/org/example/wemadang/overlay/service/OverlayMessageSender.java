package org.example.wemadang.overlay.service;

import org.example.wemadang.overlay.dto.OverlayMessage;
import org.example.wemadang.overlay.dto.OverlayMessageType;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class OverlayMessageSender {
    // 채널 주소 앞
    private static final String TOPIC = "/topic/overlay/";

    private final SimpMessagingTemplate messagingTemplate;

    public OverlayMessageSender(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    // 오버레이 키 변경 발행
    public void sendKeyChanged(String key) {
        messagingTemplate.convertAndSend(TOPIC + key, new OverlayMessage(OverlayMessageType.KEY_CHANGED));
    }
}
