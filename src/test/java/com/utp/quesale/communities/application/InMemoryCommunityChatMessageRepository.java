package com.utp.quesale.communities.application;

import com.utp.quesale.communities.domain.aggregates.CommunityChatMessage;
import com.utp.quesale.communities.domain.repositories.CommunityChatMessageRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class InMemoryCommunityChatMessageRepository implements CommunityChatMessageRepository {

    private final List<CommunityChatMessage> store = new ArrayList<>();
    private long nextId = 1;

    @Override
    public CommunityChatMessage save(CommunityChatMessage message) {
        CommunityChatMessage saved = new CommunityChatMessage(nextId++, message.getCommunityId(),
                message.getAuthorId(), message.getContent(), message.getSentAt());
        store.add(saved);
        return saved;
    }

    @Override
    public List<CommunityChatMessage> findLatestByCommunityId(Long communityId, int limit) {
        List<CommunityChatMessage> ordered = store.stream()
                .filter(m -> m.getCommunityId().equals(communityId))
                .sorted(Comparator.comparing(CommunityChatMessage::getSentAt).thenComparing(CommunityChatMessage::getId))
                .toList();
        return ordered.subList(Math.max(0, ordered.size() - limit), ordered.size());
    }
}
