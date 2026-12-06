package org.example.wemadang.streamer.domain;


import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "streamer_settings")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class StreamerSettings {

    @Id
    private Long streamerId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "streamer_id")
    private Streamer streamer;

    private Integer delayMs;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;

    public StreamerSettings(Streamer streamer) {
        this.streamer = streamer;
    }

    public void changeDelay(Integer delayMs) {
        this.delayMs = delayMs;
    }
}
