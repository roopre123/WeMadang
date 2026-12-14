package org.example.wemadang.streamer.service;

import lombok.extern.slf4j.Slf4j;
import org.example.wemadang.overlay.dto.OverlayKeyChange;
import org.example.wemadang.streamer.domain.Streamer;
import org.example.wemadang.streamer.domain.StreamerSettings;
import org.example.wemadang.streamer.exception.InvalidDelayException;
import org.example.wemadang.streamer.exception.StreamerNotFoundException;
import org.example.wemadang.streamer.repository.StreamerRepository;
import org.example.wemadang.streamer.repository.StreamerSettingsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Service
public class StreamerService {

    private final StreamerRepository streamerRepository;
    private final StreamerSettingsRepository streamerSettingsRepository;

    private static final  int DELAY_MAX = 15000;

    public StreamerService(StreamerRepository streamerRepository,
                           StreamerSettingsRepository streamerSettingsRepository) {
        this.streamerRepository = streamerRepository;
        this.streamerSettingsRepository = streamerSettingsRepository;
    }

    @Transactional
    public Optional<Streamer> findByChannelHash(String channelHash) {
        Optional<Streamer> result = streamerRepository.findByChannelHash(channelHash);
        result.ifPresent(Streamer::recordLogin);
        return result;
    }

    @Transactional
    public Streamer saveStreamer(String channelHash) {
        Optional<Streamer> result = streamerRepository.findByChannelHash(channelHash);
        if(result.isPresent()){
            result.get().recordLogin();
            return result.get();
        }
        return streamerRepository.save(new Streamer(channelHash));
    }

    @Transactional
    public void withdrawStreamer(Long id) {
        streamerRepository.deleteById(id);
    }

    // 오버레이키 조회
    public String findOverlayKey(Long id){
        return getStreamer(id).getOverlayKey();
    }

    @Transactional
    public OverlayKeyChange changeOverlayKey(Long id) {
        Streamer streamer = getStreamer(id);
        String oldKey = streamer.getOverlayKey();
        streamer.changeOverlayKey();

        String newKey = streamer.getOverlayKey();

        return new OverlayKeyChange(oldKey, newKey);
    }

    public Optional<Streamer> findByOverlayKey(String key) {
        return streamerRepository.findByOverlayKey(key);
    }

    // 딜레이 시간 조회
    public Integer findDelay(Long id) {
        Optional<StreamerSettings> result = streamerSettingsRepository.findById(id);
        return result.map(StreamerSettings::getDelayMs).orElse(null);
    }

    // 딜레이 시간 있으면 수정 없으면 저장
    @Transactional
    public Integer saveDelay(Long id, Integer delayMs) {

        // 딜레이 시간이 일정범위 벗어나면 오류로 판단
        if( delayMs == null || DELAY_MAX < delayMs || delayMs < 0 || delayMs % 100 != 0){
            throw new InvalidDelayException("딜레이 시간이 초과 범위를 벗어났습니다.");
        }
        Optional<StreamerSettings> result = streamerSettingsRepository.findById(id);

        if(result.isEmpty()){

            Streamer streamer = getStreamer(id);

            StreamerSettings settings = new StreamerSettings(streamer);
            settings.changeDelay(delayMs);
            return streamerSettingsRepository.save(settings).getDelayMs();
        }

        result.get().changeDelay(delayMs);

        return delayMs;
    }

    private Streamer getStreamer(Long id) {
        return streamerRepository.findById(id)
                .orElseThrow(() -> new StreamerNotFoundException(id));
    }
}