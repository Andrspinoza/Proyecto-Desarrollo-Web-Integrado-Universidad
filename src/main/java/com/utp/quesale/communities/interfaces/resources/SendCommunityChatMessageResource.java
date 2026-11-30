package com.utp.quesale.communities.interfaces.resources;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SendCommunityChatMessageResource(
        @NotBlank @Size(max = 500) String content
) {
}
