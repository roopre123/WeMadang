package org.example.wemadang.overlay.controller;

import org.example.wemadang.overlay.dto.OverlayState;
import org.example.wemadang.overlay.dto.OverlayStateResponse;
import org.example.wemadang.overlay.service.OverlayStateStore;
import org.example.wemadang.streamer.domain.Streamer;
import org.example.wemadang.streamer.service.StreamerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/overlay")
public class OverlayController {

    private final StreamerService streamerService;
    private final OverlayStateStore overlayStore;

    public OverlayController(StreamerService streamerService,
                             OverlayStateStore overlayStore) {

        this.streamerService = streamerService;
        this.overlayStore = overlayStore;
    }

    @GetMapping("/{key}")
    public ResponseEntity<OverlayStateResponse> getOverlayState(@PathVariable String key) {

        if(key == null || key.length() != 32){
            return ResponseEntity.notFound().build();
        }

        Optional<Streamer> result = streamerService.findByOverlayKey(key);
        if(result.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        // 현재 저장되어있는 상태값 있으면 같이 보냄
        OverlayState state = overlayStore.find(result.get().getId());

        return ResponseEntity.ok(new OverlayStateResponse(state));
    }
}
