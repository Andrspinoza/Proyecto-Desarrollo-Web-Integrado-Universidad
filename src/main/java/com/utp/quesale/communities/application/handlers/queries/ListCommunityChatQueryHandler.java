package com.utp.quesale.communities.application.handlers.queries;

import com.utp.quesale.communities.application.assemblers.CommunitiesDtoAssembler;
import com.utp.quesale.communities.application.dtos.CommunityChatMessageDto;
import com.utp.quesale.communities.application.queries.ListCommunityChatQuery;
import com.utp.quesale.communities.domain.aggregates.Community;
import com.utp.quesale.communities.domain.exceptions.CommunityNotFoundException;
import com.utp.quesale.communities.domain.exceptions.NotMemberException;
import com.utp.quesale.communities.domain.repositories.CommunityChatMessageRepository;
import com.utp.quesale.communities.domain.repositories.CommunityRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ListCommunityChatQueryHandler {

    static final int HISTORY_SIZE = 100;

    private final CommunityRepository communityRepository;
    private final CommunityChatMessageRepository chatRepository;

    public ListCommunityChatQueryHandler(CommunityRepository communityRepository,
                                         CommunityChatMessageRepository chatRepository) {
        this.communityRepository = communityRepository;
        this.chatRepository = chatRepository;
    }

    public List<CommunityChatMessageDto> handle(ListCommunityChatQuery query) {
        Community community = communityRepository.findById(query.communityId())
                .orElseThrow(() -> new CommunityNotFoundException(query.communityId()));
        if (!community.isMember(query.requesterId())) throw new NotMemberException(query.requesterId());
        return chatRepository.findLatestByCommunityId(community.getId(), HISTORY_SIZE).stream()
                .map(CommunitiesDtoAssembler::toDto)
                .toList();
    }
}
