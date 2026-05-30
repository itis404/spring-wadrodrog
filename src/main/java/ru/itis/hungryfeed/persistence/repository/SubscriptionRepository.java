package ru.itis.hungryfeed.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ru.itis.hungryfeed.persistence.entity.SubscriptionEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubscriptionRepository extends JpaRepository<SubscriptionEntity, Long> {

    @Query("""
        SELECT s
        FROM SubscriptionEntity s
        WHERE s.profile.account.id = :accountId
        """)
    List<SubscriptionEntity> findAllByAccountId(long accountId);

    @Query("""
        SELECT s
        FROM SubscriptionEntity s
        WHERE s.profile.account.id = :accountId AND 0 >= (
            SELECT COUNT(i)
            FROM InboxEntity i
            WHERE i.subscription.profile.account.id = :accountId AND NOT i.read AND NOT i.deleted
        )
        """)
    List<SubscriptionEntity> findAllOwnedUnread(long accountId);

    @Query("""
        SELECT s
        FROM SubscriptionEntity s
        WHERE s.profile.account.id = :accountId AND s.id = :id
        """)
    Optional<SubscriptionEntity> findByAccountIdAndId(long accountId, long id);

    @Query("""
        SELECT s
        FROM SubscriptionEntity s
        WHERE s.link.id = :linkId
        """)
    List<SubscriptionEntity> findAllByLinkId(long linkId);

    List<SubscriptionEntity> findAllByProfileId(long profileId);

    boolean existsByProfileIdAndLinkId(long profileId, long linkId);
}
