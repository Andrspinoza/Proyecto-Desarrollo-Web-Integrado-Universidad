package com.utp.quesale.marketplace.application.commands;

import com.utp.quesale.marketplace.domain.valueobjects.ReportReason;

public record ReportListingCommand(Long listingId, Long reporterId, ReportReason reason, String details) {
}
