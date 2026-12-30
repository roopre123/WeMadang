package org.example.wemadang.chzzk.controller;

import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.example.wemadang.auth.LoginUser;
import org.example.wemadang.chzzk.service.ChzzkChatService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
public class ChatCheckController {

    private final ChzzkChatService chatService;

    public ChatCheckController(ChzzkChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping("/check/chat/start")
    public void startChat(@AuthenticationPrincipal LoginUser user,
                         HttpSession session) {

        String accessToken = (String) session.getAttribute("accessToken");

        if(accessToken == null || accessToken.isEmpty()){
            log.warn("[ChatCheckController.startChat()] : accessToken이 없습니다.");
            return;
        }
        chatService.start(accessToken,user.streamerId());
    }

    @GetMapping("/check/chat/stop")
    public void stopChat(@AuthenticationPrincipal LoginUser user) {
        chatService.stop(user.streamerId());
    }
}
