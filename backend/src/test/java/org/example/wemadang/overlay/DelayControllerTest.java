package org.example.wemadang.overlay;

import org.example.wemadang.auth.LoginUser;
import org.example.wemadang.overlay.controller.DelayController;
import org.example.wemadang.overlay.dto.DelayMessage;
import org.example.wemadang.overlay.dto.OverlayMessageType;
import org.example.wemadang.overlay.service.DelaySignalStore;
import org.example.wemadang.overlay.service.OverlayMessageSender;
import org.example.wemadang.streamer.service.StreamerService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.mockito.Mockito.*;

public class DelayControllerTest {
    StreamerService streamerService = mock(StreamerService.class);
    OverlayMessageSender messageSender = mock(OverlayMessageSender.class);
    DelaySignalStore delaySignalStore = new DelaySignalStore();

    DelayController controller = new DelayController(streamerService, messageSender, delaySignalStore);

    @Test
    @DisplayName("딜레이 알림 아니면 송출 화면에 전송 안함")
    void notDelayStateNoSender() {
        LoginUser user = new LoginUser(1L, "테스트계정");
        DelayMessage message = new DelayMessage(OverlayMessageType.GAME_LIST, null, null);

        controller.receiveDelay(message, user);

        verify(streamerService, never()).findOverlayKey(anyLong());
        verify(messageSender, never()).sendDelay(any(), any());
    }

    @Test
    @DisplayName("딜레이 보정 수치 잘못되면 송출 화면에 전송 안함")
    void wrongDelayStateNoSender() {
        LoginUser user = new LoginUser(1L, "테스트계정");
        DelayMessage message = new DelayMessage(OverlayMessageType.DELAY_RESULT, List.of(16.0, 3.7, 3.9), 3.8);

        controller.receiveDelay(message, user);

        verify(streamerService, never()).findOverlayKey(anyLong());
        verify(messageSender, never()).sendDelay(any(), any());
    }

    @Test
    @DisplayName("정상적인 요청 시 보낸 사람의 키로 전송")
    void goodDelayState() {
        LoginUser user = new LoginUser(1L, "테스트계정");
        DelayMessage message = new DelayMessage(OverlayMessageType.DELAY_RESULT, List.of(3.5, 3.7, 3.9), 3.8);


        when(streamerService.findOverlayKey(1L)).thenReturn("key-a");

        controller.receiveDelay(message, user);

        verify(messageSender).sendDelay("key-a", message);
    }

    @Test
    @DisplayName("시간 초 측정 확인하기")
    void checkDelaySignal() {
        LoginUser user = new LoginUser(1L, "테스트계정");
        DelayMessage message = new DelayMessage(OverlayMessageType.DELAY_SIGNAL, null, null);

        controller.receiveDelay(message, user);
        controller.receiveSeen(user);
        // notNull 처럼 조건을 쓸려면 앞부분도 조건으로 사용해야함
        // 실제 값을 넣으면 마찬가지로 매개변수를 전부 실제 값으로 넣어야함 when 도 마찬가지
        verify(messageSender).sendDelaySignalTime(eq(user.streamerId()), notNull());
        controller.receiveSeen(user);
        verify(messageSender).sendDelaySignalTime(eq(user.streamerId()), isNull());
    }
}
