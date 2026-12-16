package org.example.wemadang.overlay.service;

import lombok.extern.slf4j.Slf4j;
import org.example.wemadang.streamer.service.StreamerService;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;

import java.util.Set;

@Slf4j
@Component
public class ObsConnectionListener {

    private static final String OVERLAY_TOPIC = "/topic/overlay/";

    private final ObsConnectionStore store;
    private final StreamerService streamerService;
    private final OverlayMessageSender messageSender;

    public ObsConnectionListener(ObsConnectionStore store,
                                 StreamerService streamerService,
                                 OverlayMessageSender messageSender) {
        this.store = store;
        this.streamerService = streamerService;
        this.messageSender = messageSender;
    }

    @EventListener
    public void onSubscribe(SessionSubscribeEvent event){
        // 이벤트 안의 STOMP SUBSCRIBE 메시지에서 헤더를 꺼낼 수 있게 감쌈
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());

        // 표출 페이지 구독인지 (조작 화면의 /user/queue/... 구독은 여기서 걸러짐)
        String destination = accessor.getDestination();
        boolean isOverlay = destination != null && destination.startsWith(OVERLAY_TOPIC);

        // OBS에서 열린 표출 페이지인지 (프론트가 OBS일 때만 obs: 'true'를 붙임)
        boolean isObs = "true".equals(accessor.getFirstNativeHeader("obs"));

        if (!isOverlay || !isObs) return;

        // 주소 뒷부분이 표출 키
        String key = destination.substring(OVERLAY_TOPIC.length());
        store.add(accessor.getSessionId(), accessor.getSubscriptionId(), key);

        // 확인용 로그. 주소(destination)에는 표출 키가 들어 있어서 찍지 않음
        sendStatus(key);
    }

    // 연결이 끊길 때 스프링이 부름 (세션 id만 옴 → 그 연결의 구독을 전부 지움)
    @EventListener
    public void onDisconnect(SessionDisconnectEvent event) {
        Set<String> keys = store.removeSession(event.getSessionId());

        for (String key : keys) {
            sendStatus(key);
        }
    }

    // 이 키의 주인에게 지금 OBS 연결 상태를 보냄
    private void sendStatus(String key) {
        streamerService.findByOverlayKey(key).ifPresent(streamer -> {
            boolean connected = store.isConnected(key);
            messageSender.sendObsStatus(streamer.getId(), connected);

            // 확인용 로그 (키 대신 streamerId)
            log.info("[ObsConnectionListener.sendStatus()] OBS 연결 상태 보냄 streamerId:{} connected:{}",
                    streamer.getId(), connected);
        });
    }
}
