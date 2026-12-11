package org.example.wemadang.streamer.repository;

import org.example.wemadang.streamer.domain.Streamer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StreamerRepository extends JpaRepository<Streamer, Long> {

    Optional<Streamer> findByChannelHash(String channelHash);

    Boolean existsByChannelHash(String hex);

    Optional<Streamer> findByOverlayKey(String key);
}
