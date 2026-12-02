package com.utp.quesale.chatextras.application.dtos;

import com.utp.quesale.chatextras.domain.valueobjects.ReactionTarget;

public record ReactionDto(ReactionTarget target, Long targetId, Long reactorId, String emoji) {
}
