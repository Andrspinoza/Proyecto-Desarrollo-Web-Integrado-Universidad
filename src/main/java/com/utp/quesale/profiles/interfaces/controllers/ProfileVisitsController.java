package com.utp.quesale.profiles.interfaces.controllers;

import com.utp.quesale.profiles.application.dtos.ProfileVisitorsDto;
import com.utp.quesale.profiles.application.handlers.commands.ProfileVisitHandler;
import com.utp.quesale.shared.interfaces.rest.RequestHeaders;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/students")
@Tag(name = "Profile views", description = "Quién vio mi perfil y cuántas veces")
public class ProfileVisitsController {
    private final ProfileVisitHandler handler;

    public ProfileVisitsController(ProfileVisitHandler handler) {
        this.handler = handler;
    }

    @PostMapping("/{id}/views")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Registrar que abrí el perfil de otro estudiante")
    public void register(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId, @PathVariable Long id) {
        handler.register(studentId, id);
    }

    @GetMapping("/me/views")
    @Operation(summary = "Quién vio mi perfil", description = "En el plan gratis solo se informan las cantidades.")
    public ProfileVisitorsDto visitors(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId) {
        return handler.visitorsOf(studentId);
    }
}
