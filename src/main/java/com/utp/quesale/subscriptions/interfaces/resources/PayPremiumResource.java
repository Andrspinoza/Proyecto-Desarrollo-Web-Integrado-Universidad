package com.utp.quesale.subscriptions.interfaces.resources;

import com.utp.quesale.subscriptions.domain.valueobjects.Plan;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PayPremiumResource(
        @NotNull Plan plan,
        @NotBlank @Pattern(regexp = "(tkn|ype)_(test|live)_[A-Za-z0-9]+") String token,
        @NotBlank @Email @Size(max = 120) String email
) {
}
