package org.example.wemadang.overlay.service;

import org.example.wemadang.overlay.dto.OverlayState;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

@Component
public class OverlayStateStore {

    private OverlayStateStore() {}

    // 웹소켓과 HTTP가 동시에 읽고 써도 안전한 Map
    private final ConcurrentHashMap<Long, OverlayState> overlayState = new ConcurrentHashMap<>();

    // 현재 상태값 저장
    public void save(Long id, OverlayState state) {
        overlayState.put(id, state);
    }

    // 새로 켜질 때 현재 상태값 찾기
    public OverlayState find(Long id){
        return overlayState.get(id);
    }

    // 탈퇴할 때 지우기
    public void delete(Long id){
        overlayState.remove(id);
    }
}
