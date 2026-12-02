package com.utp.quesale.confessions.domain.repositories;

import com.utp.quesale.confessions.domain.aggregates.ContentReport;
import com.utp.quesale.confessions.domain.valueobjects.ReportTarget;

public interface ContentReportRepository {
    ContentReport save(ContentReport report);

    boolean exists(ReportTarget target, Long targetId, Long reporterId);

    long count(ReportTarget target, Long targetId);
}
