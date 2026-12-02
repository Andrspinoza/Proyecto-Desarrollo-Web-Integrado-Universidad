package com.utp.quesale.iam.interfaces.resources;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ConfirmAccountDeletionResource(@NotBlank @Size(max = 6) String code,
                                             @NotBlank @Size(max = 20) String confirmationWord) {
}
