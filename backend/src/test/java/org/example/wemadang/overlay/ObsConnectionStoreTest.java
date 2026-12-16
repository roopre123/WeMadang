package org.example.wemadang.overlay;

import org.example.wemadang.overlay.service.ObsConnectionStore;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public class ObsConnectionStoreTest {


    ObsConnectionStore store = new ObsConnectionStore();

    @Test
    @DisplayName("구독 했다가 연결 끊어지면 => 연결 안 됨, 지운 키 리턴")
    void disconnect() {

        // 구독 하나 연결
        store.add("session-1","sub-0","key-aa");

        // 연결된건지 확인
        assertThat(store.isConnected("key-aa")).isTrue();

        // 구독 해제
        Set<String> key = store.removeSession("session-1");

        // 지운 키 받았는지?
        assertThat(key).containsExactly("key-aa");

        // 실제로 지워졌는지?
        assertThat(store.isConnected("key-aa")).isFalse();
    }

    @Test
    @DisplayName("같은 키 중에 하나만 끊어져도 연결 유지")
    void otherObsRemains() {
        store.add("session-1","sub-0","key-a");
        store.add("session-2","sub-0","key-a");

        store.removeSession("session-1");

        assertThat(store.isConnected("key-a")).isTrue();
    }
}
