package com.utp.quesale.communities.application.dtos;

import java.time.Instant;

public record CommunityChatMessageDto(Long id, Long communityId, Long authorId, String content, Instant sentAt) {
}
