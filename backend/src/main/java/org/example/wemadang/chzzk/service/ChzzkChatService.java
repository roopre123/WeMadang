package org.example.wemadang.chzzk.service;

import io.socket.client.Socket;
import lombok.extern.slf4j.Slf4j;
import org.example.wemadang.auth.LoginUser;
import org.example.wemadang.chzzk.chat.ChzzkChatConnector;
import org.example.wemadang.chzzk.client.ChzzkClient;
import org.example.wemadang.chzzk.token.ChzzkTokenService;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.security.authentication.event.LogoutSuccessEvent;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class ChzzkChatService {

    private static final Duration RETRY_DELAY = Duration.ofSeconds(5);   // 끊기면 다시 연결하기까지 기다리는 시간

    private final Map<Long, Socket> chatSession = new ConcurrentHashMap<>();   // 지금 연결된 통로
    private final Set<Long> wanted = ConcurrentHashMap.newKeySet();            // 채팅을 받고 싶은 사람

    private final ChzzkChatConnector chatConnector;
    private final ChzzkClient client;
    private final ChzzkTokenService tokenService;
    private final ThreadPoolTaskScheduler chatReconnectScheduler;

    public ChzzkChatService(ChzzkChatConnector chatConnector,
                            ChzzkClient client,
                            ChzzkTokenService tokenService,
                            ThreadPoolTaskScheduler chatReconnectScheduler) {
        this.chatConnector = chatConnector;
        this.client = client;
        this.tokenService = tokenService;
        this.chatReconnectScheduler = chatReconnectScheduler;
    }

    // 채팅 연결 시작
    public void start(Long streamerId) {
        wanted.add(streamerId);
        try {
            open(streamerId);
        } catch (RuntimeException e) {
            wanted.remove(streamerId);   // 시작을 못 했으니 명단에서 뺌
            throw e;                     // 실패했다는 건 부른 쪽에 그대로 알림
        }
    }

    // 채팅 연결 끊기 (웹소켓을 끊으면 채팅 구독도 같이 끝남)
    public void stop(Long streamerId) {
        wanted.remove(streamerId);       // 먼저 빼야 끊긴 뒤에 다시 연결하지 않음
        Socket socket = chatSession.remove(streamerId);
        if (socket == null) {
            log.info("끊을 채팅 연결이 없음 streamerId:{}", streamerId);
            return;
        }
        socket.disconnect();
    }

    // 로그아웃하면 스프링이 부름
    @EventListener
    public void onLogout(LogoutSuccessEvent event) {
        if (event.getAuthentication().getPrincipal() instanceof LoginUser user) {
            stop(user.streamerId());
        }
    }

    // 실제로 연결. 이미 연결돼 있으면 아무것도 안 함
    private void open(Long streamerId) {
        chatSession.computeIfAbsent(streamerId, id -> {
            if (!wanted.contains(streamerId)) return null;   // 그사이 끝냈으면 연결 안 함
            String accessToken = tokenService.getAccessToken(streamerId);
            String url = client.getSessionUrl(accessToken).url();
            return chatConnector.connect(url, streamerId, accessToken,
                    closed -> onClosed(streamerId, closed));
        });
    }

    // 연결이 끊기거나 실패하면 불림
    private void onClosed(Long streamerId, Socket closed) {
        boolean removed = chatSession.remove(streamerId, closed);
        if (removed && wanted.contains(streamerId)) {
            reserveReconnect(streamerId);
        }
    }

    // 5초 뒤에 다시 연결하도록 예약
    private void reserveReconnect(Long streamerId) {
        log.info("5초 뒤 채팅 다시 연결 streamerId:{}", streamerId);
        chatReconnectScheduler.schedule(() -> reconnect(streamerId), Instant.now().plus(RETRY_DELAY));
    }

    // 5초가 지나면 실행됨
    private void reconnect(Long streamerId) {
        try {
            open(streamerId);
        } catch (RuntimeException e) {
            log.warn("채팅 다시 연결 실패 streamerId:{} 에러:{}", streamerId, e.getClass().getSimpleName());
            if (wanted.contains(streamerId)) reserveReconnect(streamerId);   // 또 5초 뒤에
        }
    }
}