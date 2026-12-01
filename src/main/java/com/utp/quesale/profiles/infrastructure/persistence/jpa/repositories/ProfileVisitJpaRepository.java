package com.utp.quesale.profiles.infrastructure.persistence.jpa.repositories;

import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.ProfileVisitJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProfileVisitJpaRepository extends JpaRepository<ProfileVisitJpaEntity, Long> {
    Optional<ProfileVisitJpaEntity> findByViewer_IdAndViewed_Id(Long viewerId, Long viewedId);

    List<ProfileVisitJpaEntity> findByViewed_IdOrderByLastViewedAtDesc(Long viewedId);
}
