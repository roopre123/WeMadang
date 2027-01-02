package org.example.wemadang.chzzk;

import io.socket.client.Socket;
import org.example.wemadang.chzzk.chat.ChzzkChatConnector;
import org.example.wemadang.chzzk.client.ChzzkClient;
import org.example.wemadang.chzzk.client.dto.ChzzkAuthResponse;
import org.example.wemadang.chzzk.service.ChzzkChatService;
import org.example.wemadang.chzzk.token.ChzzkTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import java.time.Instant;
import java.util.function.Consumer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ChzzkChatServiceTest {

    // 가짜들. 테스트마다 새로 만들어짐
    private final ChzzkClient client = mock(ChzzkClient.class);
    private final ChzzkChatConnector connector = mock(ChzzkChatConnector.class);
    private final ChzzkTokenService tokenService = mock(ChzzkTokenService.class);
    private final ThreadPoolTaskScheduler scheduler = mock(ThreadPoolTaskScheduler.class);
    private final Socket socket = mock(Socket.class);

    private final ChzzkChatService service =
            new ChzzkChatService(connector, client, tokenService, scheduler);

    // 테스트마다 먼저 실행됨 : 가짜가 뭘 돌려줄지 정함
    @BeforeEach
    void setUp() {
        when(client.getSessionUrl(any()))
                .thenReturn(new ChzzkAuthResponse.SessionUrl("https://test"));
        when(connector.connect(any(), any(), any(), any())).thenReturn(socket);
    }

    @Test
    @DisplayName("두 번 시작해도 치지직 연결은 한 번만 한다")
    void startTwice() {
        service.start(27L);
        service.start(27L);

        verify(connector, times(1)).connect(any(), any(), any(), any());
    }

    @Test
    @DisplayName("연결이 끊기면 다시 연결한다")
    void reconnectWhenClosed() {
        // 1. 준비 : 연결한 뒤 끊김
        service.start(27L);
        Runnable reserved = closeAndGetReserved();

        // 2. 실행 : 5초가 지남
        reserved.run();

        // 3. 확인 : 처음 한 번 + 다시 한 번
        verify(connector, times(2)).connect(any(), any(), any(), any());
    }

    @Test
    @DisplayName("기다리는 동안 끝냈으면 다시 연결하지 않는다")
    void noReconnectAfterStop() {
        // 1. 준비 : 연결한 뒤 끊김
        service.start(27L);
        Runnable reserved = closeAndGetReserved();

        // 2. 실행 : 5초가 지나기 전에 끝냄 → 그다음 5초가 지남
        service.stop(27L);
        reserved.run();

        // 3. 확인 : 처음 한 번뿐
        verify(connector, times(1)).connect(any(), any(), any(), any());
    }

    // 연결을 끊고, 5초 뒤에 하려고 예약한 일을 꺼내 옴
    private Runnable closeAndGetReserved() {
        ArgumentCaptor<Consumer<Socket>> onClose = ArgumentCaptor.captor();
        verify(connector).connect(any(), any(), any(), onClose.capture());
        onClose.getValue().accept(socket);

        ArgumentCaptor<Runnable> reserved = ArgumentCaptor.captor();
        verify(scheduler).schedule(reserved.capture(), any(Instant.class));
        return reserved.getValue();
    }
}