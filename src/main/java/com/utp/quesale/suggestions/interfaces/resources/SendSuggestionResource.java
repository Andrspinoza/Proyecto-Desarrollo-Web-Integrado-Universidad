package com.utp.quesale.suggestions.interfaces.resources;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SendSuggestionResource(@NotBlank @Size(max = 1000) String text) {
}
