package ru.itis.hungryfeed.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "inbox",
        uniqueConstraints = @UniqueConstraint(columnNames = {"subscription_id", "message_id"}))
public class InboxEntity extends BaseEntity {

    @ManyToOne
    @JoinColumn(name = "subscription_id", nullable = false)
    private SubscriptionEntity subscription;

    @ManyToOne
    @JoinColumn(name = "message_id", nullable = false)
    private MessageEntity message;

    @Column(nullable = false)
    @ColumnDefault("false")
    private boolean read;

    @Column(nullable = false)
    @ColumnDefault("false")
    private boolean deleted;
}
