package com.utp.quesale.marketplace.domain.aggregates;

import com.utp.quesale.marketplace.domain.valueobjects.ReportReason;

import java.time.Instant;

public class ListingReport {
    private final Long id;
    private final Long listingId;
    private final Long reporterId;
    private final ReportReason reason;
    private final String details;
    private final Instant createdAt;

    public ListingReport(Long id, Long listingId, Long reporterId, ReportReason reason, String details, Instant createdAt) {
        if (listingId == null || listingId <= 0) throw new IllegalArgumentException("Listing id must be positive");
        if (reporterId == null || reporterId <= 0) throw new IllegalArgumentException("Reporter id must be positive");
        if (reason == null) throw new IllegalArgumentException("Reason is required");
        if (createdAt == null) throw new IllegalArgumentException("Created at is required");
        String clean = details == null || details.isBlank() ? null : details.strip();
        if (clean != null && clean.length() > 500) throw new IllegalArgumentException("The details have at most 500 characters");
        this.id = id;
        this.listingId = listingId;
        this.reporterId = reporterId;
        this.reason = reason;
        this.details = clean;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public Long getListingId() { return listingId; }
    public Long getReporterId() { return reporterId; }
    public ReportReason getReason() { return reason; }
    public String getDetails() { return details; }
    public Instant getCreatedAt() { return createdAt; }
}
