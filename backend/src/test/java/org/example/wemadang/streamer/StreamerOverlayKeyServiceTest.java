package org.example.wemadang.streamer;

import org.example.wemadang.overlay.dto.OverlayKeyChange;
import org.example.wemadang.streamer.domain.Streamer;
import org.example.wemadang.streamer.repository.StreamerRepository;
import org.example.wemadang.streamer.repository.StreamerSettingsRepository;
import org.example.wemadang.streamer.service.StreamerService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest
@ActiveProfiles("local")
public class StreamerOverlayKeyServiceTest {

    private static final String HASH = "a".repeat(64);

    @Autowired
    StreamerService streamerService;

    @Autowired
    StreamerRepository streamerRepository;

    private Long saveId;

    @Test
    @DisplayName("overlayKey 변경 테스트")
    void changeOverlayKey() {

        Streamer streamer = streamerService.saveStreamer(HASH);
        saveId = streamer.getId();

        String key = streamerService.findOverlayKey(streamer.getId());

        OverlayKeyChange keys = streamerService.changeOverlayKey(streamer.getId());

        assertThat(keys.newKey()).isNotEqualTo(key);

        String key_new = streamerService.findOverlayKey(streamer.getId());

        assertThat(keys.newKey()).isEqualTo(key_new);


    }

    @AfterEach
    public void deleteStreamer() {
        if(saveId != null){
            streamerRepository.deleteById(saveId);
        }
    }

}
