package org.example.wemadang.overlay.controller;

import org.example.wemadang.streamer.service.StreamerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/overlay")
public class OverlayController {

    private final StreamerService streamerService;

    public OverlayController(StreamerService streamerService) {
        this.streamerService = streamerService;
    }

    @GetMapping("/{key}")
    public ResponseEntity<Void> validateOverlayKey(@PathVariable String key) {

        if(key == null || key.length() != 32){
            return ResponseEntity.notFound().build();
        }

        boolean exist = streamerService.validateOverlayKey(key);
        if(!exist) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok().build();
    }
}
