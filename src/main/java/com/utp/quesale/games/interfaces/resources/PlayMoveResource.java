package com.utp.quesale.games.interfaces.resources;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PlayMoveResource(@NotBlank @Size(max = 20) String move) {
}
