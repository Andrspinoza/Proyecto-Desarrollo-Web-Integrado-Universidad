package com.utp.quesale.confessions.domain.aggregates;

import com.utp.quesale.confessions.domain.exceptions.ConfessionNotYoursException;
import com.utp.quesale.confessions.domain.services.ConfessionSafetyPolicy;
import com.utp.quesale.confessions.domain.valueobjects.ContentStatus;

import java.time.Instant;

public class Confession {
    public static final int MIN_TEXT = 10;
    public static final int MAX_TEXT = 500;

    private final Long id;
    private final Long universityId;
    private final Long authorId;
    private final String text;
    private ContentStatus status;
    private final Instant createdAt;

    public Confession(Long id, Long universityId, Long authorId, String text, ContentStatus status, Instant createdAt) {
        if (universityId == null || universityId <= 0) throw new IllegalArgumentException("University id must be positive");
        if (authorId == null || authorId <= 0) throw new IllegalArgumentException("Author id must be positive");
        String clean = text == null ? "" : text.strip();
        if (clean.length() < MIN_TEXT || clean.length() > MAX_TEXT)
            throw new IllegalArgumentException("The text must have between " + MIN_TEXT + " and " + MAX_TEXT + " characters");
        if (status == null || createdAt == null) throw new IllegalArgumentException("Status and date are required");
        this.id = id;
        this.universityId = universityId;
        this.authorId = authorId;
        this.text = clean;
        this.status = status;
        this.createdAt = createdAt;
    }

    public static Confession publish(Long universityId, Long authorId, String text, Instant now) {
        Confession confession = new Confession(null, universityId, authorId, text, ContentStatus.ACTIVE, now);
        ConfessionSafetyPolicy.check(confession.text);
        return confession;
    }

    public void remove(Long requesterId) {
        if (!authorId.equals(requesterId)) throw new ConfessionNotYoursException();
        if (status == ContentStatus.REMOVED) throw new IllegalStateException("The confession is already removed");
        status = ContentStatus.REMOVED;
    }

    public void hide() {
        if (status == ContentStatus.ACTIVE) status = ContentStatus.HIDDEN;
    }

    public boolean isWrittenBy(Long studentId) {
        return authorId.equals(studentId);
    }

    public boolean isActive() {
        return status == ContentStatus.ACTIVE;
    }

    public Long getId() { return id; }
    public Long getUniversityId() { return universityId; }
    public Long getAuthorId() { return authorId; }
    public String getText() { return text; }
    public ContentStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
