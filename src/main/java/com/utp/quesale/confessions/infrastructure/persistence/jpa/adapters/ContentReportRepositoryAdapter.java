package com.utp.quesale.confessions.infrastructure.persistence.jpa.adapters;

import com.utp.quesale.confessions.domain.aggregates.ContentReport;
import com.utp.quesale.confessions.domain.repositories.ContentReportRepository;
import com.utp.quesale.confessions.domain.valueobjects.ReportTarget;
import com.utp.quesale.confessions.infrastructure.persistence.jpa.entities.ContentReportJpaEntity;
import com.utp.quesale.confessions.infrastructure.persistence.jpa.repositories.ContentReportJpaRepository;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class ContentReportRepositoryAdapter implements ContentReportRepository {
    private final ContentReportJpaRepository repository;
    private final EntityManager entityManager;

    public ContentReportRepositoryAdapter(ContentReportJpaRepository repository, EntityManager entityManager) {
        this.repository = repository;
        this.entityManager = entityManager;
    }

    @Override
    public ContentReport save(ContentReport report) {
        ContentReportJpaEntity entity = new ContentReportJpaEntity();
        entity.setId(report.getId());
        entity.setTarget(report.getTarget());
        entity.setTargetId(report.getTargetId());
        entity.setReporter(entityManager.getReference(StudentJpaEntity.class, report.getReporterId()));
        entity.setReason(report.getReason());
        entity.setCreatedAt(report.getCreatedAt());
        ContentReportJpaEntity saved = repository.save(entity);
        return new ContentReport(saved.getId(), report.getTarget(), report.getTargetId(), report.getReporterId(),
                saved.getReason(), saved.getCreatedAt());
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
