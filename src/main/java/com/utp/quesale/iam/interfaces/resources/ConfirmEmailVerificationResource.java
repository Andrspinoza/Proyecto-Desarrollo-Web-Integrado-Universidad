package com.utp.quesale.iam.interfaces.resources;

import jakarta.validation.constraints.NotBlank;

public record ConfirmEmailVerificationResource(@NotBlank String token) {
}
