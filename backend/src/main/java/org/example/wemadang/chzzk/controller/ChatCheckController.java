package org.example.wemadang.chzzk.controller;

import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.example.wemadang.auth.LoginUser;
import org.example.wemadang.chzzk.chat.ChzzkChatConnector;
import org.example.wemadang.chzzk.client.ChzzkClient;
import org.example.wemadang.chzzk.client.dto.ChzzkAuthResponse;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
public class ChatCheckController {

    private final ChzzkClient chzzkClient;
    private final ChzzkChatConnector chatConnector;

    public ChatCheckController(ChzzkClient chzzkClient, ChzzkChatConnector chatConnector) {
        this.chzzkClient = chzzkClient;
        this.chatConnector = chatConnector;
    }

    @GetMapping("/check/chat/start")
    public void testChat(@AuthenticationPrincipal LoginUser user,
                         HttpSession session) {

        String accessToken = (String) session.getAttribute("accessToken");

        if(accessToken == null || accessToken.isEmpty()){
            log.warn("[ChatCheckController.testChat()] : accessToken이 없습니다.");
            return;
        }
        ChzzkAuthResponse.SessionUrl res = chzzkClient.getSessionUrl(accessToken);
        chatConnector.connect(res.url(), user.streamerId(), accessToken);
    }
}
