package com.utp.quesale.confessions.application.dtos;

import java.time.Instant;

public record ConfessionDto(Long id, String text, Instant createdAt, long replyCount, boolean mine) {
}
