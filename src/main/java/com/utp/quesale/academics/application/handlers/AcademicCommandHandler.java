package com.utp.quesale.academics.application.handlers;

import com.utp.quesale.academics.application.dtos.AcademicDtos.CatalogDto;
import com.utp.quesale.academics.application.services.AcademicAccess;
import com.utp.quesale.academics.domain.aggregates.AcademicReport;
import com.utp.quesale.academics.domain.aggregates.CatalogEntry;
import com.utp.quesale.academics.domain.aggregates.ProfessorReview;
import com.utp.quesale.academics.domain.aggregates.StudyMaterial;
import com.utp.quesale.academics.domain.exceptions.AcademicNotFoundException;
import com.utp.quesale.academics.domain.exceptions.DuplicateAcademicException;
import com.utp.quesale.academics.domain.repositories.AcademicRepositories.CourseRepository;
import com.utp.quesale.academics.domain.repositories.AcademicRepositories.MaterialRepository;
import com.utp.quesale.academics.domain.repositories.AcademicRepositories.ProfessorRepository;
import com.utp.quesale.academics.domain.repositories.AcademicRepositories.ReportRepository;
import com.utp.quesale.academics.domain.repositories.AcademicRepositories.ReviewRepository;
import com.utp.quesale.academics.domain.services.AcademicTextPolicy;
import com.utp.quesale.academics.domain.valueobjects.MaterialKind;
import com.utp.quesale.academics.domain.valueobjects.ReportReason;
import com.utp.quesale.academics.domain.valueobjects.ReportTarget;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

@Service
public class AcademicCommandHandler {
    public static final int MATERIAL_REPORTS_TO_HIDE = 3;
    public static final int REVIEW_REPORTS_TO_HIDE = 2;

    private final CourseRepository courses;
    private final ProfessorRepository professors;
    private final MaterialRepository materials;
    private final ReviewRepository reviews;
    private final ReportRepository reports;
    private final AcademicAccess access;
    private final Clock clock;

    public AcademicCommandHandler(CourseRepository courses, ProfessorRepository professors, MaterialRepository materials,
                                  ReviewRepository reviews, ReportRepository reports, AcademicAccess access, Clock clock) {
        this.courses = courses;
        this.professors = professors;
        this.materials = materials;
        this.reviews = reviews;
        this.reports = reports;
        this.access = access;
        this.clock = clock;
    }

    @Transactional
    public CatalogDto addCourse(Long studentId, String name) {
        Long universityId = access.universityOf(studentId);
        CatalogEntry candidate = CatalogEntry.create(universityId, name, clock.instant());
        CatalogEntry course = courses.findByName(universityId, candidate.getNormalizedName()).orElseGet(() -> courses.save(candidate));
        return new CatalogDto(course.getId(), course.getName());
    }

    @Transactional
    public CatalogDto addProfessor(Long studentId, String name) {
        Long universityId = access.universityOf(studentId);
        CatalogEntry candidate = CatalogEntry.create(universityId, name, clock.instant());
        CatalogEntry professor = professors.findByName(universityId, candidate.getNormalizedName()).orElseGet(() -> professors.save(candidate));
        return new CatalogDto(professor.getId(), professor.getName());
    }

    @Transactional
    public Long shareMaterial(Long studentId, Long courseId, Long professorId, MaterialKind kind, String title, String description,
                              byte[] file) {
        Long universityId = access.universityOf(studentId);
        access.course(courseId, universityId);
        if (professorId != null) access.professor(professorId, universityId);
        StudyMaterial material = StudyMaterial.share(universityId, courseId, professorId, studentId, kind, title, description,
                file, clock.instant());
        return materials.save(material, file).getId();
    }

    @Transactional
    public void removeMaterial(Long studentId, Long materialId) {
        access.universityOf(studentId);
        StudyMaterial material = materials.findById(materialId)
                .orElseThrow(() -> new AcademicNotFoundException("Material not found: " + materialId));
        material.remove(studentId);
        materials.update(material);
    }

    @Transactional
    public Long reviewProfessor(Long studentId, Long professorId, Long courseId, int rating, int difficulty, String text) {
        Long universityId = access.universityOf(studentId);
        access.professor(professorId, universityId);
        if (courseId != null) access.course(courseId, universityId);
        if (reviews.existsByAuthor(professorId, studentId)) throw new DuplicateAcademicException("You already reviewed this professor");
        return reviews.save(ProfessorReview.write(professorId, courseId, studentId, rating, difficulty, text, clock.instant())).getId();
    }

    @Transactional
    public void report(Long studentId, ReportTarget target, Long targetId, ReportReason reason) {
        Long universityId = access.universityOf(studentId);
        Instant now = clock.instant();
        if (target == ReportTarget.MATERIAL) {
            StudyMaterial material = materials.findById(targetId).filter(StudyMaterial::isActive)
                    .filter(m -> m.getUniversityId().equals(universityId))
                    .orElseThrow(() -> new AcademicNotFoundException("Material not found: " + targetId));
            if (material.getUploaderId().equals(studentId)) throw new IllegalArgumentException("You cannot report your own material");
            save(target, targetId, studentId, reason, now);
            if (reports.count(target, targetId) >= MATERIAL_REPORTS_TO_HIDE) {
                material.hide();
                materials.update(material);
            }
            return;
        }
        ProfessorReview review = reviews.findById(targetId).filter(ProfessorReview::isActive)
                .orElseThrow(() -> new AcademicNotFoundException("Review not found: " + targetId));
        access.professor(review.getProfessorId(), universityId);
        if (review.getAuthorId().equals(studentId)) throw new IllegalArgumentException("You cannot report your own review");
        save(target, targetId, studentId, reason, now);
        if (reports.count(target, targetId) >= REVIEW_REPORTS_TO_HIDE) {
            review.hide();
            reviews.save(review);
        }
    }

    private void save(ReportTarget target, Long targetId, Long reporterId, ReportReason reason, Instant now) {
        if (reports.exists(target, targetId, reporterId)) throw new DuplicateAcademicException("You already reported this");
        reports.save(new AcademicReport(null, target, targetId, reporterId, reason, now));
    }

    static String normalized(String text) {
        return AcademicTextPolicy.normalize(text == null ? "" : text);
    }
}
