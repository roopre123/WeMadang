package org.example.wemadang.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

@Configuration
public class ChatSchedulerConfig {

    @Bean
    public ThreadPoolTaskScheduler chatReconnectScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(1);   // 끊긴 채팅을 다시 연결하는 일만 해서 스레드 하나
        scheduler.setThreadNamePrefix("chat-reconnect-");  // 로그·스레드 목록에서 알아보기 쉽게
        return scheduler;
    }
}
