package org.example.wemadang.overlay.service;

import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ObsConnectionStore {

    // 세션 id : (구독 id : 표출 키)
    private final Map<String, Map<String, String>> sessions = new ConcurrentHashMap<>();

    // OBS 구독이 오면 적음
    public void add(String sessionId, String subscriptionId, String key) {
        sessions.computeIfAbsent(sessionId , id -> new ConcurrentHashMap<>())
                .put(subscriptionId, key);
    }

    // 연결 끊김 : 그 연결의 구독을 지우고 키를 돌려줌
    public Set<String> removeSession(String sessionId){
        Map<String, String> subscriptions = sessions.remove(sessionId);   // get → remove
        if(subscriptions == null) return Set.of();
        return new HashSet<>(subscriptions.values());
    }

    public boolean isConnected(String key){
        return sessions.values().stream()
                .anyMatch(subscriptions -> subscriptions.containsValue(key));
    }
}
