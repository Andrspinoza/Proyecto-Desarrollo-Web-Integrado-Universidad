package com.utp.quesale.connections.interfaces.resources;

import java.time.Instant;

public record AdmirerResource(Long connectionId, Long studentId, String firstName, Instant requestedAt) {
}
