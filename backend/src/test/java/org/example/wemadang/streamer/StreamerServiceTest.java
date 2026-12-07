package org.example.wemadang.streamer;

import jakarta.persistence.EntityManager;
import org.example.wemadang.streamer.domain.Streamer;
import org.example.wemadang.streamer.domain.StreamerSettings;
import org.example.wemadang.streamer.repository.StreamerSettingsRepository;
import org.example.wemadang.streamer.service.StreamerService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

// 스프링 전체 + 로컬 DB로 실행
@SpringBootTest
@ActiveProfiles("local")
// 테스트마다 끝나면 롤백 (DB에 안 남음)
@Transactional
class StreamerServiceTest {

    // 테스트용 해시. DB 규칙(소문자 16진수 64자)에 맞춰야 저장됨
    private static final String HASH = "a".repeat(64);

    @Autowired
    StreamerService streamerService;

    @Autowired
    StreamerSettingsRepository settingsRepository;

    // DB에 바로 반영하고(flush) 메모리 캐시를 비우는(clear) 도구
    @Autowired
    EntityManager em;

    @Test
    @DisplayName("가입 안 된 해시로 찾으면 비어 있다")
    void find_notJoined_empty() {
        // 저장한 적 없는 해시로 조회
        Optional<Streamer> result = streamerService.findByChannelHash(HASH);

        // 처음 온 사람이라 비어 있음 (컨트롤러가 이걸 보고 가입 화면으로 보냄)
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("가입하면 스트리머가 저장된다")
    void save_creates() {
        // 가입 (동의 버튼을 누른 상황)
        Streamer streamer = streamerService.saveStreamer(HASH);

        // DB에 들어가서 번호가 생김
        assertThat(streamer.getId()).isNotNull();
    }

    @Test
    @DisplayName("같은 해시로 두 번 가입해도 계정은 하나다")
    void save_twice_sameStreamer() {
        // 동의를 두 번 누른 상황
        Streamer first = streamerService.saveStreamer(HASH);
        Streamer second = streamerService.saveStreamer(HASH);

        // 새로 만들지 않고 기존 계정을 돌려줌
        assertThat(second.getId()).isEqualTo(first.getId());
    }

    @Test
    @DisplayName("가입 후에는 해시로 찾을 수 있다")
    void find_afterSave_present() {
        // 가입
        Streamer saved = streamerService.saveStreamer(HASH);

        // 다시 로그인한 상황에서 조회
        Optional<Streamer> result = streamerService.findByChannelHash(HASH);

        // 찾았고, 같은 계정
        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(saved.getId());
    }

    @Test
    @DisplayName("탈퇴하면 계정과 설정이 같이 지워진다")
    void withdraw_deletesStreamerAndSettings() {
        // Given: 가입하고 설정도 하나 저장
        Streamer streamer = streamerService.saveStreamer(HASH);
        settingsRepository.save(new StreamerSettings(streamer));
        Long id = streamer.getId();

        // DB에 반영하고 캐시를 비움 (캐시에 남은 설정 객체가 삭제를 방해하지 않게)
        em.flush();
        em.clear();

        // When: 탈퇴
        streamerService.withdrawStreamer(id);
        em.flush();
        em.clear();

        // Then: 계정도 설정도 DB에 없음 (설정은 ON DELETE CASCADE)
        assertThat(streamerService.findByChannelHash(HASH)).isEmpty();
        assertThat(settingsRepository.findById(id)).isEmpty();
    }
}