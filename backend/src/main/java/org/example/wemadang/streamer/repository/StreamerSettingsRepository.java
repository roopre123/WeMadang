package org.example.wemadang.streamer.repository;

import org.example.wemadang.streamer.domain.StreamerSettings;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StreamerSettingsRepository extends JpaRepository<StreamerSettings, Long> {
}
