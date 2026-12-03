package com.utp.quesale.academics.application.handlers;

import com.utp.quesale.academics.application.dtos.AcademicDtos.CatalogDto;
import com.utp.quesale.academics.application.dtos.AcademicDtos.MaterialDto;
import com.utp.quesale.academics.application.dtos.AcademicDtos.MaterialFileDto;
import com.utp.quesale.academics.application.dtos.AcademicDtos.ProfessorDetailDto;
import com.utp.quesale.academics.application.dtos.AcademicDtos.ProfessorRankingDto;
import com.utp.quesale.academics.application.dtos.AcademicDtos.ReviewDto;
import com.utp.quesale.academics.application.services.AcademicAccess;
import com.utp.quesale.academics.domain.aggregates.CatalogEntry;
import com.utp.quesale.academics.domain.aggregates.ProfessorReview;
import com.utp.quesale.academics.domain.aggregates.StudyMaterial;
import com.utp.quesale.academics.domain.exceptions.AcademicNotFoundException;
import com.utp.quesale.academics.domain.repositories.AcademicRepositories.CourseRepository;
import com.utp.quesale.academics.domain.repositories.AcademicRepositories.MaterialRepository;
import com.utp.quesale.academics.domain.repositories.AcademicRepositories.ProfessorRepository;
import com.utp.quesale.academics.domain.repositories.AcademicRepositories.ReviewRepository;
import com.utp.quesale.academics.domain.services.AcademicTextPolicy;
import com.utp.quesale.academics.domain.services.ProfessorRanking;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AcademicQueryHandler {
    public static final int LIMIT = 50;
    public static final int REVIEWS = 100;
    public static final int RANKING_REVIEWS = 2000;

    private final CourseRepository courses;
    private final ProfessorRepository professors;
    private final MaterialRepository materials;
    private final ReviewRepository reviews;
    private final AcademicAccess access;

    public AcademicQueryHandler(CourseRepository courses, ProfessorRepository professors, MaterialRepository materials,
                                ReviewRepository reviews, AcademicAccess access) {
        this.courses = courses;
        this.professors = professors;
        this.materials = materials;
        this.reviews = reviews;
        this.access = access;
    }

    @Transactional(readOnly = true)
    public List<CatalogDto> courses(Long studentId, String text) {
        Long universityId = access.universityOf(studentId);
        return courses.search(universityId, normalized(text), LIMIT).stream().map(c -> new CatalogDto(c.getId(), c.getName())).toList();
    }

    @Transactional(readOnly = true)
    public List<CatalogDto> professors(Long studentId, String text) {
        Long universityId = access.universityOf(studentId);
        return professors.search(universityId, normalized(text), LIMIT).stream().map(p -> new CatalogDto(p.getId(), p.getName())).toList();
    }

    @Transactional(readOnly = true)
    public ProfessorDetailDto professor(Long studentId, Long professorId) {
        Long universityId = access.universityOf(studentId);
        CatalogEntry professor = access.professor(professorId, universityId);
        List<ProfessorReview> visible = reviews.findActiveByProfessor(professorId, REVIEWS).stream()
                .filter(r -> !access.hiddenBetween(studentId, r.getAuthorId()))
                .toList();
        double rating = visible.stream().mapToInt(ProfessorReview::getRating).average().orElse(0);
        double difficulty = visible.stream().mapToInt(ProfessorReview::getDifficulty).average().orElse(0);
        List<ReviewDto> dtos = visible.stream()
                .map(r -> new ReviewDto(r.getId(), r.getRating(), r.getDifficulty(), r.getText(), courseName(r.getCourseId()),
                        r.getAuthorId().equals(studentId), r.getCreatedAt()))
                .toList();
        return new ProfessorDetailDto(professor.getId(), professor.getName(), round(rating), round(difficulty), visible.size(), dtos);
    }

    @Transactional(readOnly = true)
    public List<ProfessorRankingDto> ranking(Long studentId, Long courseId, ProfessorRanking.Order order) {
        Long universityId = access.universityOf(studentId);
        List<ProfessorReview> visible = reviews.findActiveByUniversity(universityId, RANKING_REVIEWS).stream()
                .filter(r -> courseId == null || courseId.equals(r.getCourseId()))
                .filter(r -> !access.hiddenBetween(studentId, r.getAuthorId()))
                .toList();
        return ProfessorRanking.rank(visible, order == null ? ProfessorRanking.Order.BEST : order).stream()
                .limit(LIMIT)
                .map(s -> new ProfessorRankingDto(s.professorId(),
                        professors.findById(s.professorId()).map(CatalogEntry::getName).orElse(""),
                        s.averageRating(), s.averageDifficulty(), s.reviewCount(), s.recommended()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MaterialDto> materials(Long studentId, Long courseId, Long professorId) {
        Long universityId = access.universityOf(studentId);
        return materials.findActive(universityId, courseId, professorId, LIMIT).stream()
                .filter(m -> !access.hiddenBetween(studentId, m.getUploaderId()))
                .map(m -> toDto(m, studentId))
                .toList();
    }

    @Transactional(readOnly = true)
    public MaterialFileDto file(Long studentId, Long materialId) {
        Long universityId = access.universityOf(studentId);
        StudyMaterial material = materials.findById(materialId)
                .filter(StudyMaterial::isActive)
                .filter(m -> m.getUniversityId().equals(universityId))
                .filter(m -> !access.hiddenBetween(studentId, m.getUploaderId()))
                .orElseThrow(() -> new AcademicNotFoundException("Material not found: " + materialId));
        byte[] data = materials.fileOf(materialId).orElseThrow(() -> new AcademicNotFoundException("Material not found: " + materialId));
        return new MaterialFileDto(data, material.getContentType(), material.getTitle());
    }

    private MaterialDto toDto(StudyMaterial m, Long viewerId) {
        return new MaterialDto(m.getId(), m.getCourseId(), courseName(m.getCourseId()), m.getProfessorId(),
                m.getProfessorId() == null ? null : professors.findById(m.getProfessorId()).map(CatalogEntry::getName).orElse(null),
                m.getKind(), m.getTitle(), m.getDescription(), m.getContentType(), m.getUploaderId().equals(viewerId), m.getCreatedAt());
    }

    private String courseName(Long courseId) {
        return courseId == null ? null : courses.findById(courseId).map(CatalogEntry::getName).orElse(null);
    }

    private static String normalized(String text) {
        return text == null ? "" : AcademicTextPolicy.normalize(text);
    }

    private static double round(double value) {
        return Math.round(value * 10) / 10.0;
    }
}
