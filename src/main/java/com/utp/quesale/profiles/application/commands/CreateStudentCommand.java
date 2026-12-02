package com.utp.quesale.profiles.application.commands;

import java.time.LocalDate;

public record CreateStudentCommand(Long universityId, String email, String firstName, String lastName, LocalDate birthDate) {
    public CreateStudentCommand(Long universityId, String email, String firstName, String lastName) {
        this(universityId, email, firstName, lastName, null);
    }
}
