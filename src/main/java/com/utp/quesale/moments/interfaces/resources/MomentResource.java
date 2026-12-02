package com.utp.quesale.moments.interfaces.resources;

import java.time.Instant;

public record MomentResource(Long id, Long authorId, String authorName, String authorPhotoUrl, String text,
                             String photoUrl, Instant createdAt, Instant expiresAt, boolean mine,
                             boolean fromConnection, boolean seenByMe) {
}
