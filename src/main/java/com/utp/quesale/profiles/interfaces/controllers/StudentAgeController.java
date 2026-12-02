package com.utp.quesale.profiles.interfaces.controllers;

import com.utp.quesale.profiles.application.handlers.commands.StudentAgeCommandHandler;
import com.utp.quesale.shared.interfaces.rest.RequestHeaders;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Tag(name = "Students", description = "Edad del estudiante y modo menor")
@RestController
@RequestMapping("/api/v1/students/me")
public class StudentAgeController {
    private final StudentAgeCommandHandler handler;

    public StudentAgeController(StudentAgeCommandHandler handler) {
        this.handler = handler;
    }

    public record BirthDateResource(@NotNull @Past LocalDate birthDate) {}

    @Operation(summary = "Fecha de nacimiento y si el estudiante actual es menor de edad")
    @GetMapping("/age")
    public StudentAgeCommandHandler.AgeStatus age(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId) {
        return handler.status(studentId);
    }

    @Operation(summary = "Registrar la fecha de nacimiento de una cuenta antigua que no la tiene; luego no se puede cambiar")
    @PutMapping("/birth-date")
    public StudentAgeCommandHandler.AgeStatus completeBirthDate(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId,
                                                               @Valid @RequestBody BirthDateResource body) {
        return handler.completeBirthDate(studentId, body.birthDate());
    }
}
