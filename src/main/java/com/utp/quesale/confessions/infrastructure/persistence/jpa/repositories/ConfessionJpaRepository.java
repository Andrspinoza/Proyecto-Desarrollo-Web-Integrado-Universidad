package com.utp.quesale.confessions.infrastructure.persistence.jpa.repositories;

import com.utp.quesale.confessions.domain.valueobjects.ContentStatus;
import com.utp.quesale.confessions.infrastructure.persistence.jpa.entities.ConfessionJpaEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface ConfessionJpaRepository extends JpaRepository<ConfessionJpaEntity, Long> {
    @Query("select c from ConfessionJpaEntity c join fetch c.author where c.university.id = :university and c.status = :status order by c.createdAt desc, c.id desc")
    List<ConfessionJpaEntity> findByUniversity(@Param("university") Long university, @Param("status") ContentStatus status, Pageable pageable);

    long countByAuthor_IdAndCreatedAtAfter(Long authorId, Instant since);
}
