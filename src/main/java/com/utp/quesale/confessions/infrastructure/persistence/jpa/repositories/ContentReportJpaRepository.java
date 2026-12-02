package com.utp.quesale.confessions.infrastructure.persistence.jpa.repositories;

import com.utp.quesale.confessions.domain.valueobjects.ReportTarget;
import com.utp.quesale.confessions.infrastructure.persistence.jpa.entities.ContentReportJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContentReportJpaRepository extends JpaRepository<ContentReportJpaEntity, Long> {
    boolean existsByTargetAndTargetIdAndReporter_Id(ReportTarget target, Long targetId, Long reporterId);

    long countByTargetAndTargetId(ReportTarget target, Long targetId);
}
