package com.utp.quesale.connections.application.dtos;

import java.time.Instant;

public record AdmirerDto(Long connectionId, Long studentId, String firstName, Instant requestedAt) {
}
