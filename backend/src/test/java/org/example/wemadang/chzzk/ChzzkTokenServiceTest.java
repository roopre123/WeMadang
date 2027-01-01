package org.example.wemadang.chzzk;

import org.example.wemadang.chzzk.client.ChzzkClient;
import org.example.wemadang.chzzk.client.dto.ChzzkAuthResponse;
import org.example.wemadang.chzzk.token.ChzzkToken;
import org.example.wemadang.chzzk.token.ChzzkTokenService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

class ChzzkTokenServiceTest {

    ChzzkClient client = mock(ChzzkClient.class);                 // 가짜 치지직
    ChzzkTokenService service = new ChzzkTokenService(client);    // 확인할 진짜 서비스

    @Test
    @DisplayName("아직 쓸 수 있으면 갱신하지 않고 그대로 준다")
    void validToken() {
        // 준비 : 1시간 남은 토큰을 보관
        service.save(27L, new ChzzkToken("access", "refresh",
                Instant.now().plus(Duration.ofHours(1))));

        // 실행
        String result = service.getAccessToken(27L);

        // 확인 : 그대로 나오고, 치지직에는 요청하지 않음
        assertThat(result).isEqualTo("access");
        verify(client, never()).refreshToken(any());
    }

    @Test
    @DisplayName("갱신하면 리프레시 토큰도 새 걸로 바뀐다")
    void refreshTwice() {
        // 준비 : 이미 만료된 토큰을 보관
        service.save(27L, new ChzzkToken("old-access", "old-refresh", Instant.now()));

        // 치지직은 새 토큰을 줌. 0초짜리라 다음에 꺼낼 때 또 갱신하게 됨
        when(client.refreshToken(any())).thenReturn(
                new ChzzkAuthResponse.TokenRequest("new-access", "new-refresh", "Bearer", "0"));

        // 실행 : 두 번 꺼냄 (두 번 갱신됨)
        String result = service.getAccessToken(27L);
        service.getAccessToken(27L);

        // 확인 : 새 액세스 토큰을 받았고, 두 번째 갱신은 새 리프레시 토큰으로 요청함
        assertThat(result).isEqualTo("new-access");
        verify(client).refreshToken(argThat(token -> token.refreshToken().equals("new-refresh")));
    }
}