package com.utp.quesale.profiles.application.dtos;

import java.time.Instant;
import java.util.List;

public record ProfileVisitorsDto(int people, int total, boolean locked, List<Visitor> visitors) {
    public record Visitor(Long studentId, int times, Instant lastViewedAt) {
    }
}
