package org.example.wemadang.chzzk.service;

import io.socket.client.Socket;
import lombok.extern.slf4j.Slf4j;
import org.example.wemadang.auth.LoginUser;
import org.example.wemadang.chzzk.chat.ChzzkChatConnector;
import org.example.wemadang.chzzk.client.ChzzkClient;
import org.example.wemadang.chzzk.token.ChzzkTokenService;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.LogoutSuccessEvent;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class ChzzkChatService {

    private final Map<Long, Socket> chatSession = new ConcurrentHashMap<>();

    private final ChzzkChatConnector chatConnector;
    private final ChzzkTokenService tokenService;
    private final ChzzkClient client;

    public ChzzkChatService(ChzzkChatConnector chatConnector,
                            ChzzkClient client,
                            ChzzkTokenService tokenService) {
        this.chatConnector = chatConnector;
        this.client = client;
        this.tokenService = tokenService;
    }

    // 채팅 연결 시작
    public void start(Long streamerId) {
        chatSession.computeIfAbsent(streamerId, id -> {
            String accessToken = tokenService.getAccessToken(streamerId);
            String url = client.getSessionUrl(accessToken).url();
            return chatConnector.connect(url, streamerId, accessToken,
                    close -> chatSession.remove(streamerId, close));
        });
    }

    // 채팅 연결 끊기
    // 이벤트나 후원 남기고 채팅만 끊을거면 치지직 채팅 연결만 끊으면 되는데 어차피 다른 정보는 없으니 웹소켓을 끊음
    public void stop(Long streamerId) {
        Socket socket = chatSession.remove(streamerId);
        if( socket == null ){
            log.info("끊을 채팅 연결이 없음 streamerId: {}", streamerId);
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
}
