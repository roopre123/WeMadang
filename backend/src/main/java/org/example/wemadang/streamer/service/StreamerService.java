package org.example.wemadang.streamer.service;

import lombok.extern.slf4j.Slf4j;
import org.example.wemadang.common.Hasher;
import org.example.wemadang.overlay.dto.OverlayKeyChange;
import org.example.wemadang.streamer.domain.Streamer;
import org.example.wemadang.streamer.exception.StreamerNotFoundException;
import org.example.wemadang.streamer.repository.StreamerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Service
public class StreamerService {

    private final StreamerRepository streamerRepository;
    public StreamerService(StreamerRepository streamerRepository) {
        this.streamerRepository = streamerRepository;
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
        Optional<Streamer> result = streamerRepository.findById(id);
        if(result.isEmpty()){
            throw new StreamerNotFoundException(id);
        }

        return result.get().getOverlayKey();
    }

    @Transactional
    public OverlayKeyChange changeOverlayKey(Long id) {
        Optional<Streamer> result = streamerRepository.findById(id);
        if(result.isEmpty()){
            throw new StreamerNotFoundException(id);
        }
        Streamer streamer = result.get();
        String oldKey = streamer.getOverlayKey();
        streamer.changeOverlayKey();
        String newKey = streamer.getOverlayKey();
        return new OverlayKeyChange(oldKey, newKey);
    }

    public boolean validateOverlayKey(String key) {
        return streamerRepository.existsByOverlayKey(key);
    }
}