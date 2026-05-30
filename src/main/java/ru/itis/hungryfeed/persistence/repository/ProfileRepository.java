package ru.itis.hungryfeed.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.itis.hungryfeed.persistence.entity.ProfileEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProfileRepository extends JpaRepository<ProfileEntity, Long> {

    List<ProfileEntity> findAllByAccountId(long accountId);

    Optional<ProfileEntity> findByAccountIdAndId(long accountId, long id);
}
