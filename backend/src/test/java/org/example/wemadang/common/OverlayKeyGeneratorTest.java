package org.example.wemadang.common;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class OverlayKeyGeneratorTest {

    @Test
    @DisplayName("키는 소문자 16진수 32자다")
    void key_format() {
        // DB 검사 규칙(V3)과 같은 모양인지
        assertThat(OverlayKeyGenerator.key()).matches("^[0-9a-f]{32}$");
    }

    @Test
    @DisplayName("부를 때마다 다른 키가 나온다")
    void key_random() {
        // 두 번 만들면 달라야 함 (무작위)
        assertThat(OverlayKeyGenerator.key()).isNotEqualTo(OverlayKeyGenerator.key());
    }
}
