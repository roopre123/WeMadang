package org.example.wemadang.streamer;

import org.example.wemadang.auth.LoginUser;
import org.example.wemadang.config.SecurityConfig;
import org.example.wemadang.overlay.dto.OverlayKeyChange;
import org.example.wemadang.overlay.service.ObsConnectionStore;
import org.example.wemadang.overlay.service.OverlayMessageSender;
import org.example.wemadang.streamer.controller.StreamerController;
import org.example.wemadang.streamer.service.StreamerService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StreamerController.class)
@Import(SecurityConfig.class)
public class StreamerOverlayKeyControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    StreamerService streamerService;

    @MockitoBean
    OverlayMessageSender messageSender;

    @MockitoBean
    ObsConnectionStore obsConnectionStore;

    // loginAs()가 만드는 것과 같은 로그인 정보 (streamerId 1)
    private UsernamePasswordAuthenticationToken loginUser() {
        return UsernamePasswordAuthenticationToken.authenticated(
                new LoginUser(1L, "테스트채널"), null,
                List.of(new SimpleGrantedAuthority("ROLE_STREAMER")));
    }

    @Test
    @DisplayName("GET + 로그인 => 방송화면 주소")
    void getLoginUserOverlayKey() throws Exception {

        // 가짜 키 : 진짜 키와 같은 모양
        String key = "a".repeat(32);

        // streamerId로 1이 불리면 위 키를 돌려주게 함
        given(streamerService.findOverlayKey(1L)).willReturn(key);

        mockMvc.perform(get("/streamer/overlayKey")
                    .with(authentication(loginUser())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overlayKey").value(key));
    }

    @Test
    @DisplayName("POST + 로그인 => 키 변경")
    void postLoginUserOverlayKey() throws Exception {
        String oldKey = "a".repeat(32);
        String newKey = "b".repeat(32);

        given(streamerService.changeOverlayKey(1L)).willReturn(new OverlayKeyChange(oldKey, newKey));

        mockMvc.perform(
                        post("/streamer/overlayKey")
                                .with(authentication(loginUser()))
                                .with(csrf())
                ).andExpect(status().isOk())
                .andExpect(jsonPath("$.overlayKey").value(newKey));

        // 서비스가 같은 키를 주기로 정해놨으니 키가 변하는건 생각하지 말고 응답하는지만 확인
        verify(messageSender).sendKeyChanged(oldKey);
    }

    @Test
    @DisplayName("POST + 로그인 + CSRF없음 -> 403")
    void PostLoginUserOverlayKeyNoneCsrf() throws Exception {

        mockMvc.perform(
                        post("/streamer/overlayKey")
                                .with(authentication(loginUser()))
                ).andExpect(status().isForbidden());

        verify(streamerService, never()).changeOverlayKey(anyLong());
    }
}