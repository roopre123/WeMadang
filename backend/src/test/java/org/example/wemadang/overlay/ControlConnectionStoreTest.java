package org.example.wemadang.overlay;

import org.example.wemadang.overlay.service.ControlConnectionStore;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ControlConnectionStoreTest {

    ControlConnectionStore store = new ControlConnectionStore();

    @Test
    @DisplayName("탭 두 개 중 하나만 닫으면 연결됨, 둘 다 닫아야 끊김")
    void otherTabRemains() {
        // 27번 스트리머가 조작 화면 탭을 두 개 엶
        store.add("a", 27L);
        store.add("b", 27L);

        // 하나를 닫음 → 하나가 남아 있음
        store.remove("a");
        assertThat(store.isConnected(27L)).isTrue();

        // 나머지도 닫음 → 하나도 없음
        store.remove("b");
        assertThat(store.isConnected(27L)).isFalse();
    }
}