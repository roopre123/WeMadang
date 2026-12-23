package org.example.wemadang.overlay.service;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class DelaySignalStore {

    private final Map<Long, Long> signalTimes = new ConcurrentHashMap<>();

    // 신호 시각 기록 (있으면 덮어씀)
    public void save(Long streamerId) {
        signalTimes.put(streamerId, System.nanoTime());
    }

    // 신호부터 지금까지 걸린 시간(초). 신호 기록이 없으면 null

    public Double take(Long streamerId) {
        long now = System.nanoTime();
        // 꺼내기와 지우기를 한 번에 (get 후 remove면 그 사이 두 번 계산될 수 있음)
        Long start = signalTimes.remove(streamerId);
        if( start == null ) return null;

        // 지금 - 신호 시각. 반올림 안 함 (0.26초가 0.3초가 되면 "너무 빠름" 판정이 틀림)
        return ( now - start ) / 1_000_000_000.0 ;
    }

    // 남은 기록 지우기 (새 회차 시작, 측정 끝)
    public void clear(Long streamerId){
        signalTimes.remove(streamerId);
    }
}
