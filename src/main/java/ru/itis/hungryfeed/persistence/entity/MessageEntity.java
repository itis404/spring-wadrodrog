package ru.itis.hungryfeed.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "message",
       uniqueConstraints = @UniqueConstraint(columnNames = {"link_id", "custom_id"}))
@Slf4j
public class MessageEntity extends BaseEntity {

    @ManyToOne
    @JoinColumn(name = "link_id", nullable = false)
    private LinkEntity link;

    @Column(length = 2048, nullable = false)
    private String customId;

    @Column(length = 2048, nullable = false)
    private String url;

    @Column(length = 2048, nullable = false)
    private String title;

    @Column(columnDefinition = "text")
    private String summary;

    @Column(columnDefinition = "text")
    private String contents;

    @Column(nullable = false)
    private LocalDateTime publishedAt;

    @Column
    private LocalDateTime updatedAt;

    @Column
    private String author;

    @Column
    private String[] categories;

    @Column(columnDefinition = "text")
    private String externalAttributes;

    @Override
    @PrePersist
    protected void prePersist() {
        super.prePersist();
        if (title != null) {
            title = title.trim();
        }
    }
}
