package com.utp.quesale.subscriptions.infrastructure.persistence.jpa.repositories;

import com.utp.quesale.subscriptions.infrastructure.persistence.jpa.entities.PremiumPaymentJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PremiumPaymentJpaRepository extends JpaRepository<PremiumPaymentJpaEntity, Long> {
    List<PremiumPaymentJpaEntity> findByStudent_IdOrderByPaidAtDesc(Long studentId);
}
