package ru.itis.hungryfeed.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "profile",
       uniqueConstraints = @UniqueConstraint(columnNames = {"account_id", "name"}))
public class ProfileEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private AccountEntity account;

    @Column(length = 32, nullable = false)
    private String name;

    @PrePersist
    @Override
    protected void prePersist() {
        super.prePersist();
        if (name != null) {
            name = name.trim();
            name = name.substring(0, Math.min(32, name.length()));
        }
    }

    @PreUpdate
    protected void preUpdate() {
        name = name.trim();
        name = name.substring(0, Math.min(32, name.length()));
    }
}
