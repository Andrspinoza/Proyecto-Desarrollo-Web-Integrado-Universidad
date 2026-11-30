package com.utp.quesale.communities.interfaces.assemblers;

import com.utp.quesale.communities.application.commands.SendCommunityChatMessageCommand;
import com.utp.quesale.communities.application.dtos.CommunityChatMessageDto;
import com.utp.quesale.communities.interfaces.resources.CommunityChatMessageResource;
import com.utp.quesale.communities.interfaces.resources.SendCommunityChatMessageResource;

public final class CommunityChatMessageResourceAssembler {

    private CommunityChatMessageResourceAssembler() {
    }

    public static SendCommunityChatMessageCommand toCommand(Long communityId, Long authorId,
                                                            SendCommunityChatMessageResource resource) {
        return new SendCommunityChatMessageCommand(communityId, authorId, resource.content());
    }

    public static CommunityChatMessageResource toResource(CommunityChatMessageDto dto) {
        return new CommunityChatMessageResource(dto.id(), dto.communityId(), dto.authorId(), dto.content(), dto.sentAt());
    }
}
