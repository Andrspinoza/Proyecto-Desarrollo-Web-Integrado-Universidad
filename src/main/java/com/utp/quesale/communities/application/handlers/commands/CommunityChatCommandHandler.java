package com.utp.quesale.communities.application.handlers.commands;

import com.utp.quesale.communities.application.assemblers.CommunitiesDtoAssembler;
import com.utp.quesale.communities.application.commands.SendCommunityChatMessageCommand;
import com.utp.quesale.communities.application.dtos.CommunityChatMessageDto;
import com.utp.quesale.communities.domain.aggregates.Community;
import com.utp.quesale.communities.domain.aggregates.CommunityChatMessage;
import com.utp.quesale.communities.domain.exceptions.CommunityNotFoundException;
import com.utp.quesale.communities.domain.repositories.CommunityChatMessageRepository;
import com.utp.quesale.communities.domain.repositories.CommunityRepository;
import com.utp.quesale.shared.domain.events.DomainEventDispatcher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CommunityChatCommandHandler {

    private final CommunityRepository communityRepository;
    private final CommunityChatMessageRepository chatRepository;
    private final DomainEventDispatcher events;

    public CommunityChatCommandHandler(CommunityRepository communityRepository,
                                       CommunityChatMessageRepository chatRepository,
                                       DomainEventDispatcher events) {
        this.communityRepository = communityRepository;
        this.chatRepository = chatRepository;
        this.events = events;
    }

    @Transactional
    public CommunityChatMessageDto handle(SendCommunityChatMessageCommand command) {
        Community community = communityRepository.findById(command.communityId())
                .orElseThrow(() -> new CommunityNotFoundException(command.communityId()));
        CommunityChatMessage saved = chatRepository.save(community.sendChatMessage(command.authorId(), command.content()));
        saved.markAsSent(community.getMemberIds());
        events.dispatch(saved);
        return CommunitiesDtoAssembler.toDto(saved);
    }
}
