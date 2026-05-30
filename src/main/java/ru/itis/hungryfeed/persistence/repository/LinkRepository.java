package ru.itis.hungryfeed.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.PathVariable;
import ru.itis.hungryfeed.persistence.entity.LinkEntity;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface LinkRepository extends JpaRepository<LinkEntity, Long> {

    boolean existsByUrl(String url);

    Optional<LinkEntity> findByUrl(String url);

    @Query("""
        SELECT l
        FROM LinkEntity l
        WHERE function(
            'date_part', 'epoch',
            FUNCTION('age', :relativeTimestamp, l.fetchedAt)
        ) >= (l.fetchInterval * 60)
        """)
    List<LinkEntity> findAllPending(@Param("relativeTimestamp") Instant relativeTimestamp);

    @Query("""
        SELECT l
        FROM LinkEntity l
        WHERE FUNCTION(
            'date_part', 'epoch',
            FUNCTION('age', :relativeTimestamp, l.fetchedAt)
        ) < (l.fetchInterval * 60)
        """)
    List<LinkEntity> findAllNotPending(@Param("relativeTimestamp") Instant relativeTimestamp);

    @Query("""
        SELECT count(m)
        FROM MessageEntity m
        WHERE m.link.id = :linkId
        """)
    long countMessages(@PathVariable("linkId") long linkId);
}
