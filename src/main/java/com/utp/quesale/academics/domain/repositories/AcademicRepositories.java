package com.utp.quesale.academics.domain.repositories;

import com.utp.quesale.academics.domain.aggregates.AcademicReport;
import com.utp.quesale.academics.domain.aggregates.CatalogEntry;
import com.utp.quesale.academics.domain.aggregates.ProfessorReview;
import com.utp.quesale.academics.domain.aggregates.StudyMaterial;
import com.utp.quesale.academics.domain.valueobjects.ReportTarget;

import java.util.List;
import java.util.Optional;

public final class AcademicRepositories {
    private AcademicRepositories() {
    }

    public interface CourseRepository {
        CatalogEntry save(CatalogEntry course);

        Optional<CatalogEntry> findById(Long id);

        Optional<CatalogEntry> findByName(Long universityId, String normalizedName);

        List<CatalogEntry> search(Long universityId, String normalizedText, int limit);
    }

    public interface ProfessorRepository {
        CatalogEntry save(CatalogEntry professor);

        Optional<CatalogEntry> findById(Long id);

        Optional<CatalogEntry> findByName(Long universityId, String normalizedName);

        List<CatalogEntry> search(Long universityId, String normalizedText, int limit);
    }

    public interface MaterialRepository {
        StudyMaterial save(StudyMaterial material, byte[] file);

        StudyMaterial update(StudyMaterial material);

        Optional<StudyMaterial> findById(Long id);

        Optional<byte[]> fileOf(Long id);

        List<StudyMaterial> findActive(Long universityId, Long courseId, Long professorId, int limit);
    }

    public interface ReviewRepository {
        ProfessorReview save(ProfessorReview review);

        Optional<ProfessorReview> findById(Long id);

        boolean existsByAuthor(Long professorId, Long authorId);

        List<ProfessorReview> findActiveByProfessor(Long professorId, int limit);

        List<ProfessorReview> findActiveByUniversity(Long universityId, int limit);
    }

    public interface ReportRepository {
        AcademicReport save(AcademicReport report);

        boolean exists(ReportTarget target, Long targetId, Long reporterId);

        long count(ReportTarget target, Long targetId);
    }
}
