package org.example.wemadang.overlay.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;

@Slf4j
@Component
public class ControlConnectionListener {

    private static final String TOPIC = "/user/queue/obs-status";

    private final ControlConnectionStore connectionStore;
    private final OverlayIdleTimer idleTimer;


    public ControlConnectionListener(ControlConnectionStore connectionStore,
                                     OverlayIdleTimer idleTimer) {
        this.connectionStore = connectionStore;
        this.idleTimer = idleTimer;
    }

    @EventListener
    public void onSubscribe(SessionSubscribeEvent event){

        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());

        String destination = accessor.getDestination();

        boolean isQueue = destination != null && destination.startsWith(TOPIC);
        if( !isQueue ) return ;

        String name = event.getUser().getName();
        Long streamerId = Long.valueOf(name);

        connectionStore.add(accessor.getSessionId(), streamerId);
        idleTimer.cancel(streamerId);

        log.info("조작 화면 연결됨 streamerId:{}", streamerId);
    }

    @EventListener
    public void onDisConnect(SessionDisconnectEvent event) {
        Long streamerId = connectionStore.remove(event.getSessionId());
        if (streamerId == null) return;

        boolean connected = connectionStore.isConnected(streamerId);
        if (!connected) idleTimer.start(streamerId);

        log.info("조작 화면 끊김 streamerId:{} 남아 있음:{}", streamerId, connected);
    }
}
