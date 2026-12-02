package com.utp.quesale.academics.infrastructure.persistence.jpa.repositories;

import com.utp.quesale.academics.domain.valueobjects.ContentStatus;
import com.utp.quesale.academics.domain.valueobjects.ReportTarget;
import com.utp.quesale.academics.infrastructure.persistence.jpa.entities.AcademicReportJpaEntity;
import com.utp.quesale.academics.infrastructure.persistence.jpa.entities.CourseJpaEntity;
import com.utp.quesale.academics.infrastructure.persistence.jpa.entities.MaterialJpaEntity;
import com.utp.quesale.academics.infrastructure.persistence.jpa.entities.ProfessorJpaEntity;
import com.utp.quesale.academics.infrastructure.persistence.jpa.entities.ReviewJpaEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CourseJpaRepository extends JpaRepository<CourseJpaEntity, Long> {
    Optional<CourseJpaEntity> findByUniversity_IdAndNormalizedName(Long universityId, String normalizedName);

    List<CourseJpaEntity> findByUniversity_IdAndNormalizedNameContainingOrderByNameAsc(Long universityId, String text, Pageable pageable);
}
