package com.utp.quesale.academics.domain.aggregates;

import com.utp.quesale.academics.domain.services.AcademicTextPolicy;
import com.utp.quesale.academics.domain.valueobjects.ContentStatus;

import java.time.Instant;

public class ProfessorReview {
    private final Long id;
    private final Long professorId;
    private final Long courseId;
    private final Long authorId;
    private final int rating;
    private final int difficulty;
    private final String text;
    private ContentStatus status;
    private final Instant createdAt;

    public ProfessorReview(Long id, Long professorId, Long courseId, Long authorId, int rating, int difficulty, String text,
                           ContentStatus status, Instant createdAt) {
        if (professorId == null || professorId <= 0) throw new IllegalArgumentException("Professor id must be positive");
        if (authorId == null || authorId <= 0) throw new IllegalArgumentException("Author id must be positive");
        if (rating < 1 || rating > 5) throw new IllegalArgumentException("The rating goes from 1 to 5");
        if (difficulty < 1 || difficulty > 5) throw new IllegalArgumentException("The difficulty goes from 1 to 5");
        String clean = text == null ? "" : text.strip();
        if (clean.length() < 10 || clean.length() > 500) throw new IllegalArgumentException("The review must have between 10 and 500 characters");
        if (status == null || createdAt == null) throw new IllegalArgumentException("Status and date are required");
        this.id = id;
        this.professorId = professorId;
        this.courseId = courseId;
        this.authorId = authorId;
        this.rating = rating;
        this.difficulty = difficulty;
        this.text = clean;
        this.status = status;
        this.createdAt = createdAt;
    }

    public static ProfessorReview write(Long professorId, Long courseId, Long authorId, int rating, int difficulty, String text,
                                        Instant now) {
        ProfessorReview review = new ProfessorReview(null, professorId, courseId, authorId, rating, difficulty, text,
                ContentStatus.ACTIVE, now);
        AcademicTextPolicy.check(review.text);
        return review;
    }

    public void hide() {
        if (status == ContentStatus.ACTIVE) status = ContentStatus.HIDDEN;
    }

    public boolean isActive() {
        return status == ContentStatus.ACTIVE;
    }

    public Long getId() { return id; }
    public Long getProfessorId() { return professorId; }
    public Long getCourseId() { return courseId; }
    public Long getAuthorId() { return authorId; }
    public int getRating() { return rating; }
    public int getDifficulty() { return difficulty; }
    public String getText() { return text; }
    public ContentStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
