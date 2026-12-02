package com.utp.quesale.moments.application.dtos;

import java.time.Instant;
import java.util.List;

public record MomentViewersDto(int people, int total, List<Viewer> viewers) {
    public record Viewer(Long studentId, String name, String photoKey, int times, Instant lastViewedAt) {
    }
}
