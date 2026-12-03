package com.utp.quesale.profiles.application.dtos;

import java.time.Instant;
import java.util.List;

public record ProfileVisitorsDto(int people, int total, boolean locked, List<Visitor> visitors, List<Hint> hints) {
    public record Visitor(Long studentId, int times, Instant lastViewedAt) {
    }

    public record Hint(String initial, String gender, boolean sameUniversity, Instant lastViewedAt) {
    }
}
