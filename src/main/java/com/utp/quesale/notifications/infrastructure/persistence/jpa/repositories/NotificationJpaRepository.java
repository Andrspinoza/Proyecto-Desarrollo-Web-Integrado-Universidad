package com.utp.quesale.notifications.infrastructure.persistence.jpa.repositories;

import com.utp.quesale.notifications.infrastructure.persistence.jpa.entities.NotificationJpaEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NotificationJpaRepository extends JpaRepository<NotificationJpaEntity, Long> {
    List<NotificationJpaEntity> findByRecipient_IdOrderByCreatedAtDescIdDesc(Long recipientId, Pageable pageable);

    long countByRecipient_IdAndReadFalse(Long recipientId);

    @Modifying
    @Query("update NotificationJpaEntity n set n.read = true where n.recipient.id = :recipient and n.read = false")
    void markAllRead(@Param("recipient") Long recipientId);
}
