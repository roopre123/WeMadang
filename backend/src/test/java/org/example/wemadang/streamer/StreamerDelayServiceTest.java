package org.example.wemadang.streamer;

import org.example.wemadang.streamer.domain.Streamer;
import org.example.wemadang.streamer.repository.StreamerRepository;
import org.example.wemadang.streamer.repository.StreamerSettingsRepository;
import org.example.wemadang.streamer.service.StreamerService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
public class StreamerDelayServiceTest {

    private static final String HASH = "d".repeat(64);

    @Autowired
    StreamerService service;

    @Autowired
    StreamerRepository streamerRepository;

    @Autowired
    StreamerSettingsRepository settingsRepository;

    private Long saveId;

    @Test
    @DisplayName("딜레이 두번 저장하기")
    void two_save() {
        // given : 세팅 정보가 없는 새 계정
        Streamer streamer = service.saveStreamer(HASH);
        saveId = streamer.getId();

        // when : 처음 저장
        service.saveDelay(saveId, 3000);
        //      : 두번째 저장
        service.saveDelay(saveId, 5000);

        // then :
        assertThat(service.findDelay(saveId)).isEqualTo(5000);
    }

    // 세팅 정보는 CASCADE로 같이 지워짐
    @AfterEach
    public void deleteStreamer() {
        if(saveId != null){
            streamerRepository.deleteById(saveId);
        }
    }
}
