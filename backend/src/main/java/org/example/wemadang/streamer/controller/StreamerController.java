package org.example.wemadang.streamer.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.wemadang.auth.LoginUser;
import org.example.wemadang.overlay.dto.ObsStatusResponse;
import org.example.wemadang.overlay.dto.OverlayKeyChange;
import org.example.wemadang.overlay.service.ObsConnectionStore;
import org.example.wemadang.overlay.service.OverlayMessageSender;
import org.example.wemadang.streamer.dto.DelayRequest;
import org.example.wemadang.streamer.dto.DelayResponse;
import org.example.wemadang.streamer.service.StreamerService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/streamer")
public class StreamerController {

    private final StreamerService streamerService;

    private final OverlayMessageSender messageSender;
    private final ObsConnectionStore obsConnectionStore;

    public StreamerController(StreamerService streamerService,
                              OverlayMessageSender messageSender,
                              ObsConnectionStore obsConnectionStore) {
        this.streamerService = streamerService;
        this.messageSender = messageSender;
        this.obsConnectionStore = obsConnectionStore;
    }

    // 오버레이 키 조회
    @GetMapping("/overlayKey")
    public ResponseEntity<Map<String, Object>> getOverlayKey(@AuthenticationPrincipal LoginUser user) {
        Long id = user.streamerId();
        String overlayKey = streamerService.findOverlayKey(id);

        return ResponseEntity.ok(Map.of("overlayKey", overlayKey));
    }

    // 오버레이 키 변경
    @PostMapping("/overlayKey")
    public ResponseEntity<Map<String, Object>> changeOverlayKey(@AuthenticationPrincipal LoginUser user) {
        Long id = user.streamerId();
        OverlayKeyChange keys = streamerService.changeOverlayKey(id);
        messageSender.sendKeyChanged(keys.oldKey());

        messageSender.sendObsStatus(id, obsConnectionStore.isConnected(keys.newKey()));

        return ResponseEntity.ok(Map.of("overlayKey", keys.newKey()));
    }

    // 딜레이 조회
    @GetMapping("/delay")
    public ResponseEntity<DelayResponse> getDelay(@AuthenticationPrincipal LoginUser user) {
        Integer delayMs = streamerService.findDelay(user.streamerId());
        return ResponseEntity.ok(new DelayResponse(delayMs));
    }

    // 딜레이 저장 (있으면 수정 없으면 저장)
    @PutMapping("/delay")
    public ResponseEntity<DelayResponse> saveDelay(@RequestBody DelayRequest request,
                                                   @AuthenticationPrincipal LoginUser user) {

        Integer delayMs = streamerService.saveDelay(user.streamerId(), request.delayMs());
        return ResponseEntity.ok(new DelayResponse(delayMs));
    }

    // OBS 연결 상태 조회
    @GetMapping("/obs-status")
    public ResponseEntity<ObsStatusResponse> getObsStatus(@AuthenticationPrincipal LoginUser user) {
        String key = streamerService.findOverlayKey(user.streamerId());

        return ResponseEntity.ok(new ObsStatusResponse(obsConnectionStore.isConnected(key)));
    }
}