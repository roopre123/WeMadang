package org.example.wemadang.overlay;

import org.example.wemadang.auth.LoginUser;
import org.example.wemadang.overlay.controller.OverlayStateController;
import org.example.wemadang.overlay.dto.OverlayMessageType;
import org.example.wemadang.overlay.dto.OverlayState;
import org.example.wemadang.overlay.service.OverlayMessageSender;
import org.example.wemadang.overlay.service.OverlayStateStore;
import org.example.wemadang.streamer.service.StreamerService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;


class OverlayStateControllerTest {

    OverlayStateStore store = mock(OverlayStateStore.class);
    StreamerService streamerService = mock(StreamerService.class);
    OverlayMessageSender sender = mock(OverlayMessageSender.class);

    OverlayStateController controller = new OverlayStateController(store, sender, streamerService);

    @Test
    @DisplayName("type이 GAME_LIST가 아니면 => 키 조회, 저장, 발행 모두 안 함")
    void notGameListIsIgnored() {

        LoginUser user = new LoginUser(1L, "테스트채널");
        OverlayState wrongState = new OverlayState(OverlayMessageType.KEY_CHANGED, null, null, null, null, null);

        controller.receiveState(wrongState, user);

        verify(streamerService, never()).findOverlayKey(anyLong());
        verify(store, never()).save(any(), any());
        verify(sender, never()).sendState(any(), any());
    }
}