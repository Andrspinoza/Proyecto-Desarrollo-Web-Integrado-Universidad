package com.utp.quesale.communities.infrastructure.persistence.jpa.mappers;

import com.utp.quesale.communities.domain.aggregates.CommunityChatMessage;
import com.utp.quesale.communities.infrastructure.persistence.jpa.entities.CommunityChatMessageJpaEntity;
import com.utp.quesale.communities.infrastructure.persistence.jpa.entities.CommunityJpaEntity;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class CommunityChatMessagePersistenceMapper {

    public CommunityChatMessage toDomain(CommunityChatMessageJpaEntity entity) {
        return new CommunityChatMessage(entity.getId(), entity.getCommunity().getId(), entity.getAuthor().getId(),
                entity.getContent(), entity.getSentAt());
    }

    public CommunityChatMessageJpaEntity toEntity(CommunityChatMessage message, CommunityJpaEntity community,
                                                  StudentJpaEntity author) {
        CommunityChatMessageJpaEntity entity = new CommunityChatMessageJpaEntity();
        entity.setId(message.getId());
        entity.setCommunity(community);
        entity.setAuthor(author);
        entity.setContent(message.getContent());
        entity.setSentAt(message.getSentAt());
        return entity;
    }
}
