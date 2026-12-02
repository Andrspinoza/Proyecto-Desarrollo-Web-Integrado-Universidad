package com.utp.quesale.confessions.application.commands;

import com.utp.quesale.confessions.domain.valueobjects.ReportReason;
import com.utp.quesale.confessions.domain.valueobjects.ReportTarget;

public record ReportContentCommand(ReportTarget target, Long targetId, Long reporterId, ReportReason reason) {
}
