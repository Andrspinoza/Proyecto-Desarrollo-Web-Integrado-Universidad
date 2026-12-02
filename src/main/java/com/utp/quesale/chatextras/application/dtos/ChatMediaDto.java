package com.utp.quesale.chatextras.application.dtos;

import com.utp.quesale.chatextras.domain.valueobjects.MediaKind;

import java.time.Instant;

public record ChatMediaDto(Long id, Long senderId, Long recipientId, MediaKind kind, String stickerCode, boolean seen,
                           boolean mine, Instant createdAt) {
}
