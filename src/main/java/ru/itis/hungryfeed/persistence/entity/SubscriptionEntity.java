package ru.itis.hungryfeed.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "subscription",
       uniqueConstraints = @UniqueConstraint(columnNames = {"profile_id", "link_id"}))
public class SubscriptionEntity extends BaseEntity {

    @ManyToOne
    @JoinColumn(name = "profile_id", nullable = false)
    private ProfileEntity profile;

    @ManyToOne
    @JoinColumn(name = "link_id", nullable = false)
    private LinkEntity link;

    @Column
    private String name;

    @Override
    @PrePersist
    protected void prePersist() {
        super.prePersist();
        if (name != null) {
            name = name.trim();
        }
    }
}
