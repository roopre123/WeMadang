package org.example.wemadang.streamer.service;

import lombok.extern.slf4j.Slf4j;
import org.example.wemadang.common.Hasher;
import org.example.wemadang.streamer.domain.Streamer;
import org.example.wemadang.streamer.repository.StreamerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Service
public class StreamerService {

    private final Hasher hasher;
    private final StreamerRepository streamerRepository;
    public StreamerService(Hasher hasher,
                           StreamerRepository streamerRepository) {
        this.hasher = hasher;
        this.streamerRepository = streamerRepository;
    }

    @Transactional
    public Streamer findOrCreate(String channelId) {
        String hex = hasher.hash(channelId);

        Optional<Streamer> result = streamerRepository.findByChannelHash(hex);

        if(result.isPresent()){
            result.get().recordLogin();
            return result.get();
        }else {
            return streamerRepository.save(new Streamer(hex));
        }
    }
}
