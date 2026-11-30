package com.utp.quesale.iam.interfaces.resources;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ConfirmEmailVerificationResource(@NotBlank @Email @Size(max = 120) String email,
                                               @NotBlank @Pattern(regexp = "[0-9]{6}") String code) {
}
