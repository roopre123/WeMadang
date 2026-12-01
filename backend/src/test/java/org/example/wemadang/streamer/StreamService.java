package org.example.wemadang.streamer;

import org.example.wemadang.streamer.domain.Streamer;
import org.example.wemadang.streamer.service.StreamerService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("local")
@Transactional
class StreamerServiceTest {

    private static final String CHANNEL_ID = "test-channel-1";

    @Autowired
    StreamerService streamerService;

    @Test
    @DisplayName("처음 로그인하면 스트리머가 저장된다")
    void firstLogin_creates() {

        Streamer streamer = streamerService.findOrCreate(CHANNEL_ID);

        assertThat(streamer.getId()).isNotNull();
    }

    @Test
    @DisplayName("같은 채널로 두 번 로그인해도 계정은 하나다")
    void secondLogin_sameStreamer() {
        Streamer first = streamerService.findOrCreate(CHANNEL_ID);
        Streamer second = streamerService.findOrCreate(CHANNEL_ID);

        assertThat(second.getId()).isEqualTo(first.getId());
    }

    @Test
    @DisplayName("DB에는 원본 채널 ID가 아니라 해시가 저장된다")
    void savesHash_notChannelId() {

        Streamer streamer = streamerService.findOrCreate(CHANNEL_ID);

        assertThat(streamer.getChannelHash())
                .isNotEqualTo(CHANNEL_ID)
                .hasSize(64);
    }
}