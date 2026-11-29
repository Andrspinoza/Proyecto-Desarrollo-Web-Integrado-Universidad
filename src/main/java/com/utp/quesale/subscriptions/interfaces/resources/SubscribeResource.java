package com.utp.quesale.subscriptions.interfaces.resources;

import com.utp.quesale.subscriptions.domain.valueobjects.Plan;
import jakarta.validation.constraints.NotNull;

public record SubscribeResource(@NotNull Plan plan) {
}
