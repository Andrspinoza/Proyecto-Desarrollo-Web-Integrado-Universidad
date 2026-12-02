package com.utp.quesale.moments.infrastructure.persistence.jpa.repositories;

import com.utp.quesale.moments.infrastructure.persistence.jpa.entities.MomentPhotoJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MomentPhotoJpaRepository extends JpaRepository<MomentPhotoJpaEntity, Long> {
}
