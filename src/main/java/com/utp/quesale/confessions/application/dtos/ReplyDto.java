package com.utp.quesale.confessions.application.dtos;

import java.time.Instant;

public record ReplyDto(Long id, String text, Instant createdAt, String revealedName, boolean mine) {
}
