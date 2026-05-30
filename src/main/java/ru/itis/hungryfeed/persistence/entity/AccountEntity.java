package ru.itis.hungryfeed.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "account")
public class AccountEntity extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String email;

    @Column(length = 62, nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    private Role role = Role.USER;

    public AccountEntity(long id) {
        super.setId(id);
    }

    @Override
    @PrePersist
    protected void prePersist() {
        super.prePersist();
        if (email != null) {
            email = email.trim();
        }
    }

    public enum Role {
        USER, ADMIN
    }
}
