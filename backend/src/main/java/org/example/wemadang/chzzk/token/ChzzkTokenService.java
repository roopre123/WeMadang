package org.example.wemadang.chzzk.token;

import lombok.extern.slf4j.Slf4j;
import org.example.wemadang.auth.LoginUser;
import org.example.wemadang.chzzk.client.ChzzkClient;
import org.example.wemadang.chzzk.client.dto.ChzzkAuthResponse;
import org.example.wemadang.common.ChzzkApiException;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.LogoutSuccessEvent;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class ChzzkTokenService {

    private final Map<Long, ChzzkToken> tokenMap = new ConcurrentHashMap<>();

    private final ChzzkClient chzzkClient;

    public ChzzkTokenService(ChzzkClient chzzkClient) {
        this.chzzkClient = chzzkClient;
    }

    // 저장한 사용자 엑세스 토큰을 준다 유효기간 10분 이하로 남거나 종료되면 새걸로
    public synchronized String getAccessToken(Long streamerId) {
        ChzzkToken token = find(streamerId);
        if (token == null) {
            throw new ChzzkApiException("보관한 토큰이 없음. 다시 로그인 필요 streamerId:" + streamerId);
        }

        Duration margin = Duration.ofMinutes(10);
        if(token.expiresWithin(margin)){
            ChzzkAuthResponse.TokenRequest res = chzzkClient.refreshToken(token);
            token = ChzzkToken.from(res);
            save(streamerId, token);
            log.debug("토큰 갱신함 streamerId:{}", streamerId);
        }
        return token.accessToken();
    }

    // 로그아웃시 저장된 토큰 삭제
    @EventListener
    public void onLogout(LogoutSuccessEvent event) {
        if (event.getAuthentication().getPrincipal() instanceof LoginUser user) {
            remove(user.streamerId());
        }
    }

    public void save(Long streamerId, ChzzkToken token) {
        tokenMap.put(streamerId, token);
    }

    public ChzzkToken find(Long streamerId) {
        return tokenMap.get(streamerId);
    }

    public void remove(Long streamerId) {
        tokenMap.remove(streamerId);
    }
}
