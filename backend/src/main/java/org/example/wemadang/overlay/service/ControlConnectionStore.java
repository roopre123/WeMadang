package org.example.wemadang.overlay.service;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ControlConnectionStore {

    private final Map<String, Long> sessions = new ConcurrentHashMap<>();

    public void add(String sessionId, Long streamerId) {
        sessions.put(sessionId, streamerId);
    }

    public Long remove(String sessionId) {
        return sessions.remove(sessionId);
    }

    public Boolean isConnected(Long streamerId) {
        return sessions.containsValue(streamerId);
    }
}
