package org.example.wemadang.auth;

import org.example.wemadang.chzzk.client.ChzzkClient;
import org.example.wemadang.common.Hasher;
import org.example.wemadang.config.SecurityConfig;
import org.example.wemadang.streamer.service.StreamerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// [구조] AuthController + 스프링 MVC만 띄움
@WebMvcTest(controllers = AuthController.class,
        properties = "app.front-url=http://localhost:5173")
@Import(SecurityConfig.class)
class AuthControllerTest {

    // [구조] 가짜 요청을 보내는 도구
    @Autowired
    MockMvc mockMvc;

    // [구조] 컨트롤러 생성자에 필요한 빈자리 채우기 (가짜)
    @MockitoBean
    ChzzkClient chzzkClient;

    @MockitoBean
    StreamerService streamerService;

    @MockitoBean
    Hasher hasher;

    // 약속 ①② : 로그아웃하면 세션이 지워지고 204
    @Test
    void 로그아웃하면_세션이_무효화된다() throws Exception {
        // Given: 로그인된 세션
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("channelName", "테스트채널");
        session.setAttribute("accessToken", "test-token");

        // When : CSRF 토큰과 로그인 사용자를 붙여서 POST
        mockMvc.perform(post("/auth/logout")
                    // 올바른 CSRF 토큰을 넣음
                    .with(csrf())
                    // 로그인한 사용자인척
                    .with(user("tester"))
                    // 위에서 만든 세션을 들고 요청
                    .session(session))
                // Then 시큐리티 로그아웃 성공 핸들러가 204
                .andExpect(status().isNoContent());

        // Then: 세션이 지워짐
        assertThat(session.isInvalid()).isTrue();
    }

    // 약속 ③ : 로그인 안 해도 에러 없음
    @Test
    void 로그인_안한_상태에서도_로그아웃은_성공한다() throws Exception {
        // 로그인 없이 CSRF 토큰만 붙여 POST
        mockMvc.perform(post("/auth/logout").with(csrf()))
                // 지울 게 없어도 204
                .andExpect(status().isNoContent());
    }

    // 약속 ④ : GET은 막힘
    @Test
    void 로그아웃은_GET으로_호출할_수_없다() throws Exception {
        // Given: 로그인된 세션
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("accessToken", "test-token");

        // When: GET으로 같은 주소 호출 (로그아웃 필터는 POST만 처리)
        mockMvc.perform(get("/auth/logout").with(user("tester")).session(session));

        // Then: 세션이 그대로 살아 있음
        assertThat(session.isInvalid()).isFalse();
    }

    @Test
    void CSRF_토큰_없이_로그아웃하면_403() throws Exception {
        // 로그인은 했지만 토큰 없이 POST (다른 사이트가 몰래 보낸 요청과 같음)
        mockMvc.perform(post("/auth/logout").with(user("tester")))
                // CsrfFilter가 막아서 403
                .andExpect(status().isForbidden());
    }
}