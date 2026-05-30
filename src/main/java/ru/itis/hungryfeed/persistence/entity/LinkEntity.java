package ru.itis.hungryfeed.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "link")
public class LinkEntity extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String url;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private LocalDateTime fetchedAt;

    @Column(nullable = false)
    private int fetchInterval;

    public int getFetchIn() {
        LocalDateTime fetchTime = fetchedAt.plusMinutes(fetchInterval);
        return Math.max((int) LocalDateTime.now(ZoneOffset.UTC).until(fetchTime, ChronoUnit.MINUTES), 0);
    }

    @Override
    @PrePersist
    protected void prePersist() {
        super.prePersist();
        if (url != null) {
            url = url.trim();
        }
        if (title != null) {
            title = title.trim();
        }
        if (fetchedAt == null) {
            fetchedAt = LocalDateTime.of(2000, 1, 1, 0, 0);
        }
        if (fetchInterval == 0) {
            fetchInterval = 15;
        }
    }

    @PreUpdate
    protected void preUpdate() {
        if (title == null) {
            title = "";
        }
    }
}
