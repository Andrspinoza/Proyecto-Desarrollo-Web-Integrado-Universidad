package com.utp.quesale.complaints.infrastructure.persistence.jpa.repositories;

import com.utp.quesale.complaints.infrastructure.persistence.jpa.entities.ComplaintJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComplaintJpaRepository extends JpaRepository<ComplaintJpaEntity, Long> {
}
