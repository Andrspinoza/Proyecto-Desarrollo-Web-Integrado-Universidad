package com.utp.quesale.shared.interfaces.rest;

import com.utp.quesale.shared.domain.features.FeatureFlags;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/features")
@Tag(name = "Features", description = "Funciones encendidas en este servidor")
public class FeaturesController {
    private final FeatureFlags flags;

    public FeaturesController(FeatureFlags flags) {
        this.flags = flags;
    }

    @GetMapping
    @Operation(summary = "Funciones nuevas encendidas o apagadas")
    public Map<String, Boolean> features() {
        return flags.snapshot();
    }
}
