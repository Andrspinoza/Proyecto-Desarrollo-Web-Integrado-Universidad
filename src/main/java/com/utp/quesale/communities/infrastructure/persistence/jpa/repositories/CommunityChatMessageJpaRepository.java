package com.utp.quesale.communities.infrastructure.persistence.jpa.repositories;

import com.utp.quesale.communities.infrastructure.persistence.jpa.entities.CommunityChatMessageJpaEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommunityChatMessageJpaRepository extends JpaRepository<CommunityChatMessageJpaEntity, Long> {
    List<CommunityChatMessageJpaEntity> findByCommunity_IdOrderBySentAtDescIdDesc(Long communityId, Pageable page);
}
