package ru.itis.hungryfeed.persistence.repository;

import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.PathVariable;
import ru.itis.hungryfeed.persistence.entity.InboxEntity;

@Repository
public interface InboxRepository extends JpaRepository<InboxEntity, Long> {

    boolean existsBySubscriptionIdAndMessageId(long subscriptionId, long messageId);

    void deleteAllBySubscriptionId(long subscriptionId);

    @Query("""
        SELECT COUNT(i)
        FROM InboxEntity i
        WHERE i.subscription.id = :subscriptionId AND NOT i.read AND NOT i.deleted
        """)
    int countUnreadItems(long subscriptionId);

    @Query("""
        SELECT i
        FROM InboxEntity i
        WHERE i.subscription.id = :subscriptionId AND NOT deleted
        ORDER BY i.message.publishedAt DESC
        """)
    Page<InboxEntity> findAllForFeed(@PathVariable("subscriptionId") long subscriptionId, Pageable pageable);

    @Modifying
    @Transactional
    @Query("""
        UPDATE InboxEntity i
        SET i.read = TRUE
        WHERE i.subscription.id = :subscriptionId
        """)
    void markAllAsRead(@PathVariable("subscriptionId") long subscriptionId);
}
