package com.utp.quesale.iam.interfaces.resources;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RequestAccountDeletionResource(@NotBlank @Size(max = 72) String password) {
}
