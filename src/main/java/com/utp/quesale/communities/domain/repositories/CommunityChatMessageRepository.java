package com.utp.quesale.communities.domain.repositories;

import com.utp.quesale.communities.domain.aggregates.CommunityChatMessage;

import java.util.List;

public interface CommunityChatMessageRepository {
    CommunityChatMessage save(CommunityChatMessage message);

    List<CommunityChatMessage> findLatestByCommunityId(Long communityId, int limit);
}
