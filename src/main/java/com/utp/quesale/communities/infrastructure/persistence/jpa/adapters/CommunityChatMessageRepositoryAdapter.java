package com.utp.quesale.communities.infrastructure.persistence.jpa.adapters;

import com.utp.quesale.communities.domain.aggregates.CommunityChatMessage;
import com.utp.quesale.communities.domain.repositories.CommunityChatMessageRepository;
import com.utp.quesale.communities.infrastructure.persistence.jpa.entities.CommunityJpaEntity;
import com.utp.quesale.communities.infrastructure.persistence.jpa.mappers.CommunityChatMessagePersistenceMapper;
import com.utp.quesale.communities.infrastructure.persistence.jpa.repositories.CommunityChatMessageJpaRepository;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Repository
public class CommunityChatMessageRepositoryAdapter implements CommunityChatMessageRepository {
    private final CommunityChatMessageJpaRepository repository;
    private final CommunityChatMessagePersistenceMapper mapper;
    private final EntityManager entityManager;

    public CommunityChatMessageRepositoryAdapter(CommunityChatMessageJpaRepository repository,
                                                 CommunityChatMessagePersistenceMapper mapper,
                                                 EntityManager entityManager) {
        this.repository = repository;
        this.mapper = mapper;
        this.entityManager = entityManager;
    }

    @Override
    @Transactional
    public CommunityChatMessage save(CommunityChatMessage message) {
        return mapper.toDomain(repository.save(mapper.toEntity(message,
                entityManager.getReference(CommunityJpaEntity.class, message.getCommunityId()),
                entityManager.getReference(StudentJpaEntity.class, message.getAuthorId()))));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommunityChatMessage> findLatestByCommunityId(Long communityId, int limit) {
        List<CommunityChatMessage> latest = new ArrayList<>(repository
                .findByCommunity_IdOrderBySentAtDescIdDesc(communityId, PageRequest.of(0, limit)).stream()
                .map(mapper::toDomain)
                .toList());
        Collections.reverse(latest);
        return latest;
    }
}
