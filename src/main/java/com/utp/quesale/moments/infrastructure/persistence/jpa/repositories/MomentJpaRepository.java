package com.utp.quesale.moments.infrastructure.persistence.jpa.repositories;

import com.utp.quesale.moments.infrastructure.persistence.jpa.entities.MomentJpaEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface MomentJpaRepository extends JpaRepository<MomentJpaEntity, Long> {
    @Query("select m from MomentJpaEntity m join fetch m.author where m.expiresAt > :now order by m.createdAt desc")
    List<MomentJpaEntity> findActive(@Param("now") Instant now, Pageable pageable);

    long countByAuthor_IdAndExpiresAtAfter(Long authorId, Instant now);

    @Query("select m.id from MomentJpaEntity m where m.expiresAt <= :now")
    List<Long> findExpiredIds(@Param("now") Instant now);
}
