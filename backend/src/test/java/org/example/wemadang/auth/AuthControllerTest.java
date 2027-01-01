package org.example.wemadang.auth;

import org.example.wemadang.chzzk.client.ChzzkClient;
import org.example.wemadang.chzzk.service.ChzzkChatService;
import org.example.wemadang.chzzk.token.ChzzkTokenService;
import org.example.wemadang.common.Hasher;
import org.example.wemadang.config.SecurityConfig;
import org.example.wemadang.overlay.service.OverlayStateStore;
import org.example.wemadang.streamer.service.StreamerService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;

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

    @MockitoBean
    OverlayStateStore overlayStore;

    @MockitoBean
    ChzzkChatService chatService;

    @MockitoBean
    ChzzkTokenService chzzkTokenService;

    // 로그아웃하면 세션이 지워지고 204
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

    // 로그인 안 해도 에러 없음
    @Test
    void 로그인_안한_상태에서도_로그아웃은_성공한다() throws Exception {
        // 로그인 없이 CSRF 토큰만 붙여 POST
        mockMvc.perform(post("/auth/logout").with(csrf()))
                // 지울 게 없어도 204
                .andExpect(status().isNoContent());
    }

    // GET은 막힘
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

    // loginAs()가 만드는 것과 같은 로그인 정보 (streamerId 1)
    private UsernamePasswordAuthenticationToken loginUser() {
        return UsernamePasswordAuthenticationToken.authenticated(
                new LoginUser(1L, "테스트채널"), null,
                List.of(new SimpleGrantedAuthority("ROLE_STREAMER")));
    }

    @Test
    void 탈퇴하면_계정을_지우고_세션을_끝낸다() throws Exception {

        // Given: 로그인 때 담기는 값이 있는 세션
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("accessToken", "test-token");

        // When: 로그인 + CSRF 토큰으로 DELETE
        mockMvc.perform(delete("/auth/withdraw")
                        .with(authentication(loginUser()))
                        .with(csrf())
                        .session(session))
                // Then : 200 + 시작 화면 경로
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.redirect").value("/?withdraw=ok"));

        // Then: 세션의 id(1)로 삭제를 불렀고, 세션은 지워짐
        verify(streamerService).withdrawStreamer(1L);
        assertThat(session.isInvalid()).isTrue();
    }

    @Test
    void CSRF_토큰_없이_탈퇴하면_403() throws Exception {
        // 로그인은 했지만 토큰 없이 DELETE
        mockMvc.perform(delete("/auth/withdraw").with(authentication(loginUser())))
                .andExpect(status().isForbidden());

        // 막혔으니 삭제도 안 불림
        verify(streamerService, never()).withdrawStreamer(anyLong());
    }

    @Test
    @DisplayName("회원가입 동의 페이지에서 다시 로그인 버튼을 눌러 진행하면 메인화면으로 이도")
    void agreePageLoginMainPage() throws Exception {
        given(chzzkClient.buildLoginBuilder(any())).willReturn("https://chzzk.example/login");
        mockMvc.perform(get("/auth/chzzk/login?returnToPath=/signup&returnFromPath=/signup"))
                .andExpect(status().isFound())
                .andExpect(request().sessionAttribute("loginReturnToPath", "/"))
                .andExpect(request().sessionAttribute("loginReturnFromPath", "/"));

    }

}