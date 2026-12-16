package org.example.wemadang.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.config.annotation.web.socket.EnableWebSocketSecurity;
import org.springframework.security.messaging.access.intercept.MessageMatcherDelegatingAuthorizationManager;

@Configuration
// 메시지 검사를 켬. CONNECT 때 CSRF 토큰 검사도 같이 켜짐
// HTTP 세션의 로그인 정보(LoginUser)가 웹소켓으로 그대로 넘어옴
@EnableWebSocketSecurity
public class WebSocketSecurityConfig {

    // 메시지 종류·주소별 규칙. 위에서부터 보고 처음 맞는 규칙 하나만 적용 (SecurityConfig와 같음)
    @Bean
    AuthorizationManager<Message<?>> messageAuthorizationManager(
            MessageMatcherDelegatingAuthorizationManager.Builder messages) {

        messages
                // 주소가 없는 메시지(CONNECT, DISCONNECT, 연결 유지 신호)는 누구나
                .nullDestMatcher().permitAll()

                // simpSubscribeDestMatchers : 구독은 허용하고 클라이언트가 이 주소로 메세지 보내는건 막는다
                // 구독은 누구나 가능 하지만 채널 키를 알아야 가능
                .simpSubscribeDestMatchers("/topic/overlay/*").permitAll()

                // 조작 화면 전용 주소 구독 : 로그인 한 사람만
                .simpSubscribeDestMatchers("/user/queue/**").authenticated()

                // 서버(컨트롤러)로 보내는 메시지는 로그인한 사람만 (조작 화면)
                .simpDestMatchers("/app/**").authenticated()

                // 나머지는 전부 막음 (예: /topic 으로 직접 보내기, 다른 채널 구독)
                .anyMessage().denyAll();

        // 규칙을 묶어서 등록
        return messages.build();
    }
}
