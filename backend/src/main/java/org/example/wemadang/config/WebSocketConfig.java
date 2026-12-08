package org.example.wemadang.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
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

    // 주소 앞부분으로 "누가 처리할지" 나누기

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // /topic으로 시작하는 채널은 스프링 중계소가 구독자에게 뿌림
        registry.enableSimpleBroker("/topic");

        // /app 으로 시작하는 메세지는 컨트롤러(@MessageMapping)가 받아서 /topic으로 발행함
        // 즉 클라이언트가 /app으로 메세지 발행하는데 직접 못하니 서버에 요청해서 /topic으로 발행
        registry.setApplicationDestinationPrefixes("/app");
    }
}
