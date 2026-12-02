package com.utp.quesale.academics.domain.aggregates;

import com.utp.quesale.academics.domain.exceptions.AcademicNotAllowedException;
import com.utp.quesale.academics.domain.services.AcademicTextPolicy;
import com.utp.quesale.academics.domain.valueobjects.ContentStatus;
import com.utp.quesale.academics.domain.valueobjects.MaterialKind;

import java.time.Instant;

public class StudyMaterial {
    public static final int MAX_BYTES = 1_048_576;

    private final Long id;
    private final Long universityId;
    private final Long courseId;
    private final Long professorId;
    private final Long uploaderId;
    private final MaterialKind kind;
    private final String title;
    private final String description;
    private final String contentType;
    private ContentStatus status;
    private final Instant createdAt;

    public StudyMaterial(Long id, Long universityId, Long courseId, Long professorId, Long uploaderId, MaterialKind kind,
                         String title, String description, String contentType, ContentStatus status, Instant createdAt) {
        if (universityId == null || courseId == null || uploaderId == null) throw new IllegalArgumentException("University, course and uploader are required");
        if (kind == null || status == null || createdAt == null) throw new IllegalArgumentException("Kind, status and date are required");
        String cleanTitle = title == null ? "" : title.strip();
        if (cleanTitle.length() < 3 || cleanTitle.length() > 100) throw new IllegalArgumentException("The title must have between 3 and 100 characters");
        String cleanDescription = description == null ? "" : description.strip();
        if (cleanDescription.length() > 500) throw new IllegalArgumentException("The description has at most 500 characters");
        if (contentType == null || contentType.isBlank()) throw new IllegalArgumentException("Content type is required");
        this.id = id;
        this.universityId = universityId;
        this.courseId = courseId;
        this.professorId = professorId;
        this.uploaderId = uploaderId;
        this.kind = kind;
        this.title = cleanTitle;
        this.description = cleanDescription;
        this.contentType = contentType;
        this.status = status;
        this.createdAt = createdAt;
    }

    public static StudyMaterial share(Long universityId, Long courseId, Long professorId, Long uploaderId, MaterialKind kind,
                                      String title, String description, byte[] file, Instant now) {
        if (file == null || file.length == 0) throw new IllegalArgumentException("The file is empty");
        if (file.length > MAX_BYTES) throw new IllegalArgumentException("The file must be at most 1 MB");
        StudyMaterial material = new StudyMaterial(null, universityId, courseId, professorId, uploaderId, kind, title,
                description, detect(file), ContentStatus.ACTIVE, now);
        AcademicTextPolicy.check(material.title, material.description);
        return material;
    }

    public void remove(Long requesterId) {
        if (!uploaderId.equals(requesterId)) throw new AcademicNotAllowedException("Only the uploader can remove this material");
        if (status == ContentStatus.REMOVED) throw new IllegalStateException("The material is already removed");
        status = ContentStatus.REMOVED;
    }

    public void hide() {
        if (status == ContentStatus.ACTIVE) status = ContentStatus.HIDDEN;
    }

    public boolean isActive() {
        return status == ContentStatus.ACTIVE;
    }

    static String detect(byte[] data) {
        if (data.length >= 4 && data[0] == '%' && data[1] == 'P' && data[2] == 'D' && data[3] == 'F') return "application/pdf";
        if (data.length >= 3 && (data[0] & 0xFF) == 0xFF && (data[1] & 0xFF) == 0xD8 && (data[2] & 0xFF) == 0xFF) return "image/jpeg";
        if (data.length >= 8 && (data[0] & 0xFF) == 0x89 && data[1] == 'P' && data[2] == 'N' && data[3] == 'G') return "image/png";
        throw new IllegalArgumentException("The file must be a PDF, JPEG or PNG");
    }

    public Long getId() { return id; }
    public Long getUniversityId() { return universityId; }
    public Long getCourseId() { return courseId; }
    public Long getProfessorId() { return professorId; }
    public Long getUploaderId() { return uploaderId; }
    public MaterialKind getKind() { return kind; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getContentType() { return contentType; }
    public ContentStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
