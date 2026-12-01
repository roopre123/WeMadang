package org.example.wemadang.common;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class HasherTest {

    private final Hasher hasher = new Hasher("a".repeat(32));

    @Test
    @DisplayName("같은 채널 ID는 항상 같은 해시가 나온다")
    void streamId_sameHash() {
        String fir = hasher.hash("channel-1");
        String sec = hasher.hash("channel-1");

        assertThat(fir).isEqualTo(sec);
    }

    @Test
    @DisplayName("다른 채널 ID는 항상 다른 해시가 나온다")
    void streamId_notSameHash() {
        String fir = hasher.hash("channel-1");
        String sec = hasher.hash("channel-2");

        assertThat(fir).isNotEqualTo(sec);
    }
}
