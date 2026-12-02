package com.utp.quesale.moments.application.dtos;

import java.time.Instant;

public record MomentDto(Long id, Long authorId, String authorName, String authorPhotoKey, String text,
                        boolean hasPhoto, Instant createdAt, Instant expiresAt, boolean mine,
                        boolean fromConnection, boolean seenByMe) {
}
