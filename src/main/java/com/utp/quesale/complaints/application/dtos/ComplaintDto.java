package com.utp.quesale.complaints.application.dtos;

import com.utp.quesale.complaints.domain.valueobjects.ComplaintKind;

import java.time.Instant;

public record ComplaintDto(Long id, String code, ComplaintKind kind, Instant createdAt, int responseBusinessDays, String email) {
}
