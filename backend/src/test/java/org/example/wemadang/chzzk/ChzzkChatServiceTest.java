package org.example.wemadang.chzzk;

import io.socket.client.Socket;
import org.example.wemadang.chzzk.chat.ChzzkChatConnector;
import org.example.wemadang.chzzk.client.ChzzkClient;
import org.example.wemadang.chzzk.client.dto.ChzzkAuthResponse;
import org.example.wemadang.chzzk.service.ChzzkChatService;
import org.example.wemadang.chzzk.token.ChzzkTokenService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ChzzkChatServiceTest {

    @Test
    @DisplayName("두 번 시작해도 치지직 연결은 한 번만 한다")
    void startTwice() {
        // 1. 준비 : 가짜를 만들고, 부르면 뭘 돌려줄지 정함
        ChzzkClient client = mock(ChzzkClient.class);
        ChzzkChatConnector connector = mock(ChzzkChatConnector.class);
        ChzzkTokenService tokenService = mock(ChzzkTokenService.class);



        when(client.getSessionUrl(any()))
                .thenReturn(new ChzzkAuthResponse.SessionUrl("https://test"));
        Socket socket = mock(Socket.class);
        when(connector.connect(any(), any(), any(), any()))
                .thenReturn(socket);

        ChzzkChatService service = new ChzzkChatService(connector, client, tokenService);

        // 2. 실행 : 27번이 두 번 시작
        service.start( 27L);
        service.start( 27L);

        // 3. 확인 : 연결은 한 번만 불렸어야 함
        verify(connector, times(1)).connect(any(), any(), any(), any());
    }
}