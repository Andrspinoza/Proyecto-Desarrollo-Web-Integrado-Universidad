package com.utp.quesale.confessions.application.dtos;

import java.util.List;

public record ConfessionDetailDto(ConfessionDto confession, List<ReplyDto> replies) {
}
