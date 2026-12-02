package com.utp.quesale.academics.domain.aggregates;

import com.utp.quesale.academics.domain.valueobjects.ReportReason;
import com.utp.quesale.academics.domain.valueobjects.ReportTarget;

import java.time.Instant;

public record AcademicReport(Long id, ReportTarget target, Long targetId, Long reporterId, ReportReason reason, Instant createdAt) {
    public AcademicReport {
        if (target == null || reason == null || createdAt == null) throw new IllegalArgumentException("Target, reason and date are required");
        if (targetId == null || targetId <= 0) throw new IllegalArgumentException("Target id must be positive");
        if (reporterId == null || reporterId <= 0) throw new IllegalArgumentException("Reporter id must be positive");
    }
}
