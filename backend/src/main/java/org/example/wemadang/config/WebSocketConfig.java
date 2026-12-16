package org.example.wemadang.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
// 스프링이 메시지 중계소(브로커)를 만들고 STOMP 메시지를 받게 켬
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    // 웹 소켓 연결 주소 등록
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // 기본값으로 같은 사이트에서만 연결 가능. 다른 사이트에서는 연결 못 함
        registry.addEndpoint("/ws");
    }

    // 하트비트 신호를 정해진 시간마다 보내고, 상대 신호가 끊겼는지 검사하는 작업 예약기
    // 빈으로 만들어서 서버가 켜질 때 시작하고 꺼질 때 정리되게 함
    @Bean
    public ThreadPoolTaskScheduler heartbeatScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(1);                        // 10초마다 한 글자 보내는 가벼운 일이라 스레드 하나
        scheduler.setThreadNamePrefix("ws-heartbeat-");  // 로그·스레드 목록에서 알아보기 쉽게
        return scheduler;
    }

    // 주소 앞부분으로 "누가 처리할지" 나누기
    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // /topic : 여러 명이 듣는 채널 (표출페이지용)
        // /queue : 조작 화면에게 보내는 채널 (OBS 브라우저에서 열렸을 때 연결 상태 전송용)
        registry.enableSimpleBroker("/topic", "/queue")
                // 하트비트 {서버가 보내는 간격, 클라이언트에게 기대하는 간격}
                // 신호가 끊어지면 소리 없이 끊긴 연결도 수십 초 안에 정리
                .setHeartbeatValue(new long[]{10000, 10000})
                .setTaskScheduler(heartbeatScheduler());

        // /app 으로 시작하는 메세지는 컨트롤러(@MessageMapping)가 받아서 /topic으로 발행함
        // 즉 클라이언트가 /app으로 메세지 발행하는데 직접 못하니 서버에 요청해서 /topic으로 발행
        registry.setApplicationDestinationPrefixes("/app");
    }
}
