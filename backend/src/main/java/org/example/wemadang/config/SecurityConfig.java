package org.example.wemadang.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

@Configuration
public class SecurityConfig {

    // 해당 빈이 있으면 기본 체인(팝업, 로그인 폼 있는 화면) 을 쓰지 않고 해당 빈을 사용한다.
    // 돌려주는 타입을 보고 빈을 찾는다.
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        CookieCsrfTokenRepository csrfTokenRepository = CookieCsrfTokenRepository.withHttpOnlyFalse();

        csrfTokenRepository.setCookiePath("/");

        http
                // 경로별 접근 규칙 시작
                // 1) 주소별 규칙 : 위에서부터 차례로 보고, 처음 맞는 규칙 하나만 적용 컨텍스트패스는 빼고 경로 사용
                .authorizeHttpRequests(auth -> auth
                        // 스프링 내부 에러 주소 (막으면 500이 401로 가려짐)
                        .requestMatchers("/error").permitAll()

                        // 게임 목록·단건 : 로그인 없이 공개
                        .requestMatchers(HttpMethod.GET, "/games").permitAll()

                        // 게임 정보 조회 : 송출용 화면에서 필요해 제외함, 어차피 게임 진행은 불가능 하게 할 예정
                        .requestMatchers(HttpMethod.GET, "/games/{id}").permitAll()

                        // 치지직 로그인 시작·콜백 : 로그인하러 가는 길이라 로그인 전이어야 함
                        .requestMatchers("/auth/chzzk/login", "/auth/chzzk/callback").permitAll()

                        // 로그인 여부 확인 : 로그인 안 했으면 loggedIn=false를 줘야 함
                        .requestMatchers("/auth/me").permitAll()

                        // 가입 대기 확인·동의·취소 : 가입 대기는 아직 인증 전 (세션의 해시로 따로 검사)
                        .requestMatchers("/auth/signup", "/auth/signup/cancel").permitAll()

                        // 웹소켓 연결 주소 : 방송 화면은 로그인 없이 연결해야 함
                        // 메시지별 검사는 WebSocketSecurityConfig가 따로 함
                        .requestMatchers("/ws/**").permitAll()

                        // 방송 송출용 화면의 오버레이 키 검증
                        .requestMatchers(HttpMethod.GET,"/overlay/{key}").permitAll()

                        // csrf 요청 엔드포인트
                        .requestMatchers(HttpMethod.GET, "/auth/csrf").permitAll()

                        // 나머지는 전부 로그인 필요 (항상 맨 마지막)
                        .anyRequest().authenticated()
                )

                // 2) 로그인 안 했을 때 : 로그인 페이지·팝업 대신 401만
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                )

                // 3) 로그아웃 설정
                .logout(logout -> logout

                        // CSRF가 켜져 있어서 POST만 받음
                        .logoutUrl("/auth/logout")

                        // 세션을 동쨰로 지움, Security와 일반 세션이 같이 지워짐
                        .invalidateHttpSession(true)

                        // 브라우저의 세션 쿠기도 지움
                        .deleteCookies("JSESSIONID")

                        // 성공하면 로그인 페이지로 이동하지 않고 204만 응답
                        .logoutSuccessHandler(
                                new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT))

                )

                // 4) CSRF 설정 : 토큰 없는 POST, PUT, DELETE는 403
                .csrf( csrf -> csrf

                        // SPA용 설정. 쿠키로 토큰을 내려주고, 헤더(X-XSRF-TOKEN)로 온 토큰을 확인
                        .spa()

                        // 위에서 만든 저장소를 사용(쿠키 경로 /)
                        .csrfTokenRepository(csrfTokenRepository)
                );

        // 3) 설정한 내용으로 필터 체인을 만들어 반환
        return http.build();
    }
}
