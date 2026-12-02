package com.utp.quesale.academics.infrastructure.persistence.jpa.adapters;

import com.utp.quesale.academics.domain.aggregates.AcademicReport;
import com.utp.quesale.academics.domain.repositories.AcademicRepositories.ReportRepository;
import com.utp.quesale.academics.domain.valueobjects.ReportTarget;
import com.utp.quesale.academics.infrastructure.persistence.jpa.entities.AcademicReportJpaEntity;
import com.utp.quesale.academics.infrastructure.persistence.jpa.repositories.AcademicReportJpaRepository;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class AcademicReportRepositoryAdapter implements ReportRepository {
    private final AcademicReportJpaRepository repository;
    private final EntityManager entityManager;

    public AcademicReportRepositoryAdapter(AcademicReportJpaRepository repository, EntityManager entityManager) {
        this.repository = repository;
        this.entityManager = entityManager;
    }

    @Override
    public AcademicReport save(AcademicReport report) {
        AcademicReportJpaEntity entity = new AcademicReportJpaEntity();
        entity.setTarget(report.target());
        entity.setTargetId(report.targetId());
        entity.setReporter(entityManager.getReference(StudentJpaEntity.class, report.reporterId()));
        entity.setReason(report.reason());
        entity.setCreatedAt(report.createdAt());
        AcademicReportJpaEntity saved = repository.save(entity);
        return new AcademicReport(saved.getId(), report.target(), report.targetId(), report.reporterId(), report.reason(), report.createdAt());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean exists(ReportTarget target, Long targetId, Long reporterId) {
        return repository.existsByTargetAndTargetIdAndReporter_Id(target, targetId, reporterId);
    }

    @Override
    @Transactional(readOnly = true)
    public long count(ReportTarget target, Long targetId) {
        return repository.countByTargetAndTargetId(target, targetId);
    }
}
