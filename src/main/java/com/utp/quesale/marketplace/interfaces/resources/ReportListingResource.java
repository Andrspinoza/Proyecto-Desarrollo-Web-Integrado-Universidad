package com.utp.quesale.marketplace.interfaces.resources;

import com.utp.quesale.marketplace.domain.valueobjects.ReportReason;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReportListingResource(@NotNull ReportReason reason, @Size(max = 500) String details) {
}
