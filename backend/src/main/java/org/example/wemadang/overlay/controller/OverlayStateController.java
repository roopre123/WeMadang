package org.example.wemadang.overlay.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.wemadang.auth.LoginUser;
import org.example.wemadang.overlay.dto.OverlayMessageType;
import org.example.wemadang.overlay.dto.OverlayState;
import org.example.wemadang.overlay.service.OverlayMessageSender;
import org.example.wemadang.overlay.service.OverlayStateStore;
import org.example.wemadang.streamer.service.StreamerService;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;

@Slf4j
@Controller
public class OverlayStateController {

    private final OverlayStateStore store;
    private final OverlayMessageSender messageSender;
    private final StreamerService streamerService;
    public OverlayStateController(OverlayStateStore store,
                                  OverlayMessageSender messageSender,
                                  StreamerService streamerService) {
        this.store = store;
        this.messageSender = messageSender;
        this.streamerService = streamerService;
    }

    // 변경된 상태 전달
    @MessageMapping("/overlay/state")
    public void receiveState(OverlayState state,
                             @AuthenticationPrincipal LoginUser user) {

        if(!OverlayMessageType.GAME_LIST.equals(state.type())){
            log.warn("[OverlayStateController.receiveState()] : type이 GAME_LIST가 아님 streamerId:{}", user.streamerId());
            return ;
        }

        String key = streamerService.findOverlayKey(user.streamerId());
        // 현재 상태 저장
        store.save(user.streamerId(), state);

        messageSender.sendState(key, state);
    }
}
