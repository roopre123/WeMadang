package org.example.wemadang.overlay.service;

import lombok.extern.slf4j.Slf4j;
import org.example.wemadang.streamer.service.StreamerService;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;

// 조작 화면이 다 닫히면 30초 뒤 송출 화면을 빈 배경으로
@Slf4j
@Component
public class OverlayIdleTimer {

    private static final Duration WAIT = Duration.ofSeconds(30);

    // streamerId : 예약표 (취소할 때 필요)
    private final Map<Long, ScheduledFuture<?>> timers = new ConcurrentHashMap<>();

    private final ThreadPoolTaskScheduler heartbeatScheduler; // WebSocketConfig에서 만든 예약기를 같이 씀

    private final OverlayStateStore stateStore;
    private final StreamerService streamerService;
    private final OverlayMessageSender messageSender;

    public OverlayIdleTimer(ThreadPoolTaskScheduler heartbeatScheduler,
                            OverlayStateStore stateStore,
                            StreamerService streamerService,
                            OverlayMessageSender messageSender) {
        this.heartbeatScheduler = heartbeatScheduler;
        this.stateStore = stateStore;
        this.streamerService = streamerService;
        this.messageSender = messageSender;
    }

    // 30초 뒤 실행 예약
    public void start(Long streamerId) {
        cancel(streamerId); // 이미 있으면 취소하고 새로
        timers.put(streamerId,
                heartbeatScheduler.schedule(() -> run(streamerId), Instant.now().plus(WAIT)));
        log.info("빈 배경 예약 streamerId:{}", streamerId);
    }

    // 예약 취소 (없으면 아무 일 없음)
    public void cancel(Long streamerId) {
        ScheduledFuture<?> timer = timers.remove(streamerId);
        if (timer != null) timer.cancel(false);
    }

    // 30초가 지나면 실행됨
    private void run(Long streamerId) {
        timers.remove(streamerId);
        log.info("빈 배경으로 바꿀 때 streamerId:{}", streamerId);

        stateStore.delete(streamerId);
        String key = streamerService.findOverlayKey(streamerId);
        messageSender.sendIdle(key);
    }
}