package com.utp.quesale.moments.interfaces.resources;

import java.time.Instant;
import java.util.List;

public record MomentViewersResource(int people, int total, List<Viewer> viewers) {
    public record Viewer(Long studentId, String name, String photoUrl, int times, Instant lastViewedAt) {
    }
}
