package org.example.wemadang.streamer.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.example.wemadang.common.OverlayKeyGenerator;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "streamers")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Streamer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String channelHash;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant lastLoginAt;

    @Column(nullable = false, length = 32, unique = true)
    private String overlayKey;

    public Streamer(String channelHash) {
        this.channelHash = channelHash;
        this.lastLoginAt = Instant.now();
        this.overlayKey = OverlayKeyGenerator.key();
    }

    public void recordLogin() {
        this.lastLoginAt = Instant.now();
    }

    // 사용자 변환
    public void changeOverlayKey() {
        this.overlayKey = OverlayKeyGenerator.key();
    }
}
