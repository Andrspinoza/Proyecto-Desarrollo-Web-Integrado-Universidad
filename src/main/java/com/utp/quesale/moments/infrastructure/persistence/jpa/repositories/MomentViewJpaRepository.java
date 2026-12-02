package com.utp.quesale.moments.infrastructure.persistence.jpa.repositories;

import com.utp.quesale.moments.infrastructure.persistence.jpa.entities.MomentViewJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface MomentViewJpaRepository extends JpaRepository<MomentViewJpaEntity, Long> {
    Optional<MomentViewJpaEntity> findByMoment_IdAndViewer_Id(Long momentId, Long viewerId);

    @Query("select v from MomentViewJpaEntity v join fetch v.viewer where v.moment.id = :momentId order by v.lastViewedAt desc")
    List<MomentViewJpaEntity> findByMomentId(@Param("momentId") Long momentId);

    @Query("select v.moment.id from MomentViewJpaEntity v where v.viewer.id = :viewerId and v.moment.id in :momentIds")
    List<Long> findViewedMomentIds(@Param("viewerId") Long viewerId, @Param("momentIds") Collection<Long> momentIds);

    @Modifying
    @Query("delete from MomentViewJpaEntity v where v.moment.id in :momentIds")
    void deleteByMomentIds(@Param("momentIds") Collection<Long> momentIds);
}
