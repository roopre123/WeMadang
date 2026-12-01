package org.example.wemadang.streamer.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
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

    public Streamer(String channelHash) {
        this.channelHash = channelHash;
        this.lastLoginAt = Instant.now();
    }

    public void recordLogin() {
        this.lastLoginAt = Instant.now();
    }
}
