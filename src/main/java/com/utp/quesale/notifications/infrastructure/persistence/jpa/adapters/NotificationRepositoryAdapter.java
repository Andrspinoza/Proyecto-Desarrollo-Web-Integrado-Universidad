package com.utp.quesale.notifications.infrastructure.persistence.jpa.adapters;

import com.utp.quesale.notifications.domain.aggregates.Notification;
import com.utp.quesale.notifications.domain.repositories.NotificationRepository;
import com.utp.quesale.notifications.infrastructure.persistence.jpa.entities.NotificationJpaEntity;
import com.utp.quesale.notifications.infrastructure.persistence.jpa.repositories.NotificationJpaRepository;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class NotificationRepositoryAdapter implements NotificationRepository {
    private final NotificationJpaRepository repository;
    private final EntityManager entityManager;

    public NotificationRepositoryAdapter(NotificationJpaRepository repository, EntityManager entityManager) {
        this.repository = repository;
        this.entityManager = entityManager;
    }

    @Override
    public Notification save(Notification notification) {
        NotificationJpaEntity entity = new NotificationJpaEntity();
        entity.setId(notification.getId());
        entity.setRecipient(entityManager.getReference(StudentJpaEntity.class, notification.getRecipientId()));
        entity.setKind(notification.getKind());
        entity.setActorId(notification.getActorId());
        entity.setReferenceId(notification.getReferenceId());
        entity.setCount(notification.getCount());
        entity.setRead(notification.isRead());
        entity.setCreatedAt(notification.getCreatedAt());
        return toDomain(repository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Notification> findById(Long id) {
        return repository.findById(id).map(NotificationRepositoryAdapter::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Notification> findRecent(Long recipientId, int limit) {
        return repository.findByRecipient_IdOrderByCreatedAtDescIdDesc(recipientId, PageRequest.of(0, limit)).stream()
                .map(NotificationRepositoryAdapter::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long countUnread(Long recipientId) {
        return repository.countByRecipient_IdAndReadFalse(recipientId);
    }

    @Override
    public void markAllRead(Long recipientId) {
        repository.markAllRead(recipientId);
    }

    private static Notification toDomain(NotificationJpaEntity entity) {
        return new Notification(entity.getId(), entity.getRecipient().getId(), entity.getKind(), entity.getActorId(),
                entity.getReferenceId(), entity.getCount(), entity.isRead(), entity.getCreatedAt());
    }
}
