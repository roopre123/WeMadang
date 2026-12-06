package org.example.wemadang.streamer;

import jakarta.persistence.EntityManager;
import org.example.wemadang.streamer.domain.Streamer;
import org.example.wemadang.streamer.domain.StreamerSettings;
import org.example.wemadang.streamer.repository.StreamerRepository;
import org.example.wemadang.streamer.repository.StreamerSettingsRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("local")
@Transactional
public class StreamerRepositoryTest {

    private static final String HASH = "a".repeat(64);

    @Autowired
    StreamerRepository streamerRepository;

    @Autowired
    StreamerSettingsRepository settingsRepository;

    @Autowired
    EntityManager entityManager;

    @Test
    @DisplayName("저장한 스트리머를 해시로 찾을 수 있다.")
    void findByChannelHash_found() {

        streamerRepository.saveAndFlush(new Streamer(HASH));

        assertThat(streamerRepository.findByChannelHash(HASH)).isPresent();
    }

    @Test
    @DisplayName("없는 해시는 빈 값이다")
    void noneHash_empty(){
        Streamer streamer = new Streamer(HASH);
        assertThat(streamerRepository.findByChannelHash(streamer.getChannelHash())).isEmpty();
    }

    @Test
    @DisplayName("같은 해시는 두번 저장할 수 없다")
    void sameHash_doneSave() {
        streamerRepository.save(new Streamer(HASH));

        assertThatThrownBy(() -> streamerRepository.saveAndFlush(new Streamer(HASH)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("64글자 hex가 아니면 저장할 수 없다")
    void not64hex_doneSave() {
        assertThatThrownBy(() -> streamerRepository.save(new Streamer("a".repeat(32))))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("설정은 스트리머 id를 키로 쓰고 처음엔 미설정이다")
    void firstStreamer_noneSetting() {
        Streamer streamer = streamerRepository.saveAndFlush(new Streamer(HASH));

        StreamerSettings settings = settingsRepository.saveAndFlush(new StreamerSettings(streamer));

        assertThat(settings.getStreamerId()).isEqualTo(streamer.getId());
        assertThat(settings.getDelayMs()).isNull();
    }
}
