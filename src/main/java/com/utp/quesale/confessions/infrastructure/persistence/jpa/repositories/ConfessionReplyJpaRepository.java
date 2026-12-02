package com.utp.quesale.confessions.infrastructure.persistence.jpa.repositories;

import com.utp.quesale.confessions.domain.valueobjects.ContentStatus;
import com.utp.quesale.confessions.infrastructure.persistence.jpa.entities.ConfessionReplyJpaEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface ConfessionReplyJpaRepository extends JpaRepository<ConfessionReplyJpaEntity, Long> {
    @Query("select r from ConfessionReplyJpaEntity r join fetch r.author where r.confession.id = :confession and r.status = :status order by r.createdAt asc, r.id asc")
    List<ConfessionReplyJpaEntity> findByConfession(@Param("confession") Long confession, @Param("status") ContentStatus status, Pageable pageable);

    @Query("select r.confession.id, count(r) from ConfessionReplyJpaEntity r where r.confession.id in :ids and r.status = :status group by r.confession.id")
    List<Object[]> countByConfessions(@Param("ids") Collection<Long> ids, @Param("status") ContentStatus status);
}
