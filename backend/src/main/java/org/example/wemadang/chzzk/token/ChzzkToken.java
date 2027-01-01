package org.example.wemadang.chzzk.token;

import org.example.wemadang.chzzk.client.dto.ChzzkAuthResponse;

import java.time.Duration;
import java.time.Instant;

public record ChzzkToken(String accessToken,
                         String refreshToken,
                         Instant expiresAt) {
    // 치지직 응답 → 우리가 보관하는 모양. "몇 초 동안"을 "언제까지"로 바꿈
    public static ChzzkToken from(ChzzkAuthResponse.TokenRequest res) {
        return new ChzzkToken(res.accessToken(), res.refreshToken(),
                Instant.now().plusSeconds(Long.parseLong(res.expiresIn())));
    }

    // 만료됐거나, margin 안에 만료되는지
    public boolean expiresWithin(Duration margin) {
        return Instant.now().plus(margin).isAfter(expiresAt);
    }
}
