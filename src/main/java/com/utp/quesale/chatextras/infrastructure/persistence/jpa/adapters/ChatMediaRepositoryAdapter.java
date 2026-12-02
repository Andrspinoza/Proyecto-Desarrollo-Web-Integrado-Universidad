package com.utp.quesale.chatextras.infrastructure.persistence.jpa.adapters;

import com.utp.quesale.chatextras.domain.aggregates.ChatMedia;
import com.utp.quesale.chatextras.domain.repositories.ChatMediaRepository;
import com.utp.quesale.chatextras.infrastructure.persistence.jpa.entities.ChatMediaJpaEntity;
import com.utp.quesale.chatextras.infrastructure.persistence.jpa.repositories.ChatMediaJpaRepository;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class ChatMediaRepositoryAdapter implements ChatMediaRepository {
    private final ChatMediaJpaRepository repository;
    private final EntityManager entityManager;

    public ChatMediaRepositoryAdapter(ChatMediaJpaRepository repository, EntityManager entityManager) {
        this.repository = repository;
        this.entityManager = entityManager;
    }

    @Override
    public ChatMedia save(ChatMedia media) {
        ChatMediaJpaEntity entity = new ChatMediaJpaEntity();
        entity.setId(media.getId());
        entity.setSender(entityManager.getReference(StudentJpaEntity.class, media.getSenderId()));
        entity.setRecipient(entityManager.getReference(StudentJpaEntity.class, media.getRecipientId()));
        entity.setKind(media.getKind());
        entity.setStickerCode(media.getStickerCode());
        entity.setMimeType(media.getMimeType());
        entity.setData(media.getData());
        entity.setSeenAt(media.getSeenAt());
        entity.setCreatedAt(media.getCreatedAt());
        return toDomain(repository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ChatMedia> findById(Long id) {
        return repository.findById(id).map(ChatMediaRepositoryAdapter::toDomain);
    }

    @Override
    public Optional<ChatMedia> findByIdForUpdate(Long id) {
        return repository.findByIdForUpdate(id).map(ChatMediaRepositoryAdapter::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChatMedia> findBetween(Long studentId, Long otherStudentId, int limit) {
        return repository.findBetween(studentId, otherStudentId, PageRequest.of(0, limit)).stream()
                .map(ChatMediaRepositoryAdapter::toListItem)
                .toList();
    }

    private static ChatMedia toDomain(ChatMediaJpaEntity entity) {
        return new ChatMedia(entity.getId(), entity.getSender().getId(), entity.getRecipient().getId(), entity.getKind(),
                entity.getStickerCode(), entity.getMimeType(), entity.getData(), entity.getSeenAt(), entity.getCreatedAt());
    }

    private static ChatMedia toListItem(ChatMediaJpaEntity entity) {
        return new ChatMedia(entity.getId(), entity.getSender().getId(), entity.getRecipient().getId(), entity.getKind(),
                entity.getStickerCode(), entity.getMimeType(), null, entity.getSeenAt(), entity.getCreatedAt());
    }
}
