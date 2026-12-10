package org.example.wemadang.streamer.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.wemadang.auth.LoginUser;
import org.example.wemadang.overlay.dto.OverlayKeyChange;
import org.example.wemadang.overlay.service.OverlayMessageSender;
import org.example.wemadang.streamer.service.StreamerService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/streamer")
public class StreamerController {

    @Value("${app.front-url}")
    private String frontUrl;

    private final String OVERLAY_URL = "/overlay";

    private final StreamerService streamerService;

    private final OverlayMessageSender messageSender;

    public StreamerController(StreamerService streamerService,
                              OverlayMessageSender messageSender) {
        this.streamerService = streamerService;
        this.messageSender = messageSender;
    }

    @GetMapping("/overlayKey")
    public ResponseEntity<Map<String, Object>> getOverlayKey(@AuthenticationPrincipal LoginUser user) {
        Long id = user.streamerId();
        String overlayKey = streamerService.findOverlayKey(id);
        String url = frontUrl + OVERLAY_URL + "/" + overlayKey;

        return ResponseEntity.ok(Map.of("overlayUri", url));
    }

    @PostMapping("/overlayKey")
    public ResponseEntity<Map<String, Object>> changeOverlayKey(@AuthenticationPrincipal LoginUser user) {
        Long id = user.streamerId();
        OverlayKeyChange keys = streamerService.changeOverlayKey(id);
        messageSender.sendKeyChanged(keys.oldKey());
        String url = frontUrl + OVERLAY_URL + "/" + keys.newKey();

        return ResponseEntity.ok(Map.of("overlayUri", url));
    }
}