package com.utp.quesale.subscriptions.infrastructure.persistence.jpa.repositories;

import com.utp.quesale.subscriptions.infrastructure.persistence.jpa.entities.SubscriptionJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SubscriptionJpaRepository extends JpaRepository<SubscriptionJpaEntity, Long> {
    Optional<SubscriptionJpaEntity> findFirstByStudent_IdOrderByStartedAtDescIdDesc(Long studentId);
}
