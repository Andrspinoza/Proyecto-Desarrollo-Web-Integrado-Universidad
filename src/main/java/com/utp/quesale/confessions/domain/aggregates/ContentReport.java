package com.utp.quesale.confessions.domain.aggregates;

import com.utp.quesale.confessions.domain.valueobjects.ReportReason;
import com.utp.quesale.confessions.domain.valueobjects.ReportTarget;

import java.time.Instant;

public class ContentReport {
    private final Long id;
    private final ReportTarget target;
    private final Long targetId;
    private final Long reporterId;
    private final ReportReason reason;
    private final Instant createdAt;

    public ContentReport(Long id, ReportTarget target, Long targetId, Long reporterId, ReportReason reason, Instant createdAt) {
        if (target == null) throw new IllegalArgumentException("Target is required");
        if (targetId == null || targetId <= 0) throw new IllegalArgumentException("Target id must be positive");
        if (reporterId == null || reporterId <= 0) throw new IllegalArgumentException("Reporter id must be positive");
        if (reason == null || createdAt == null) throw new IllegalArgumentException("Reason and date are required");
        this.id = id;
        this.target = target;
        this.targetId = targetId;
        this.reporterId = reporterId;
        this.reason = reason;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public ReportTarget getTarget() { return target; }
    public Long getTargetId() { return targetId; }
    public Long getReporterId() { return reporterId; }
    public ReportReason getReason() { return reason; }
    public Instant getCreatedAt() { return createdAt; }
}
