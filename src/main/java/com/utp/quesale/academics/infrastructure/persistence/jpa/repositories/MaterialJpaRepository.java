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

public interface MaterialJpaRepository extends JpaRepository<MaterialJpaEntity, Long> {
    @Query("select m from MaterialJpaEntity m where m.university.id = :university and m.status = :status and (:course is null or m.course.id = :course) and (:professor is null or m.professor.id = :professor) order by m.createdAt desc, m.id desc")
    List<MaterialJpaEntity> findActive(@Param("university") Long university, @Param("course") Long course,
                                       @Param("professor") Long professor, @Param("status") ContentStatus status, Pageable pageable);
}
