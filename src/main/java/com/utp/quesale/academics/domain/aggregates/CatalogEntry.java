package com.utp.quesale.academics.domain.aggregates;

import com.utp.quesale.academics.domain.services.AcademicTextPolicy;

import java.time.Instant;

public class CatalogEntry {
    private final Long id;
    private final Long universityId;
    private final String name;
    private final String normalizedName;
    private final Instant createdAt;

    public CatalogEntry(Long id, Long universityId, String name, Instant createdAt) {
        if (universityId == null || universityId <= 0) throw new IllegalArgumentException("University id must be positive");
        String clean = name == null ? "" : name.strip().replaceAll("\\s+", " ");
        if (clean.length() < 3 || clean.length() > 80) throw new IllegalArgumentException("The name must have between 3 and 80 characters");
        if (createdAt == null) throw new IllegalArgumentException("Created at is required");
        this.id = id;
        this.universityId = universityId;
        this.name = clean;
        this.normalizedName = AcademicTextPolicy.normalize(clean);
        this.createdAt = createdAt;
    }

    public static CatalogEntry create(Long universityId, String name, Instant now) {
        CatalogEntry entry = new CatalogEntry(null, universityId, name, now);
        AcademicTextPolicy.check(entry.name);
        return entry;
    }

    public Long getId() { return id; }
    public Long getUniversityId() { return universityId; }
    public String getName() { return name; }
    public String getNormalizedName() { return normalizedName; }
    public Instant getCreatedAt() { return createdAt; }
}
