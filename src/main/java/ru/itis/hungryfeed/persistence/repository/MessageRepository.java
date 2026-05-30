package ru.itis.hungryfeed.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.PathVariable;
import ru.itis.hungryfeed.persistence.entity.MessageEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface MessageRepository extends JpaRepository<MessageEntity, Long> {

    Optional<MessageEntity> findByCustomId(String customId);

    @Query("""
        SELECT m
        FROM MessageEntity m
        WHERE m.link.id = :linkId
        ORDER BY m.publishedAt DESC
        LIMIT :limit
        """)
    List<MessageEntity> findAllByLinkId(@PathVariable("linkId") long linkId, @PathVariable("limit") long limit);
}
