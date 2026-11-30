package com.utp.quesale.communities.application.commands;

public record SendCommunityChatMessageCommand(Long communityId, Long authorId, String content) {
}
