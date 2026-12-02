package com.utp.quesale.profiles.application.handlers.commands;

import com.utp.quesale.profiles.application.exceptions.StudentNotFoundException;
import com.utp.quesale.profiles.domain.aggregates.Student;
import com.utp.quesale.profiles.domain.repositories.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

@Service
public class StudentAgeCommandHandler {
    private static final ZoneId LIMA = ZoneId.of("America/Lima");

    private final StudentRepository students;
    private final Clock clock;

    public StudentAgeCommandHandler(StudentRepository students, Clock clock) {
        this.students = students;
        this.clock = clock;
    }

    public record AgeStatus(LocalDate birthDate, boolean missing, boolean minor) {}

    @Transactional(readOnly = true)
    public AgeStatus status(Long studentId) {
        return toStatus(require(studentId));
    }

    @Transactional
    public AgeStatus completeBirthDate(Long studentId, LocalDate birthDate) {
        Student student = require(studentId);
        student.completeBirthDate(birthDate, today());
        return toStatus(students.update(student));
    }

    private AgeStatus toStatus(Student student) {
        LocalDate birth = student.getBirthDate();
        return new AgeStatus(birth, birth == null, student.isMinorOn(today()));
    }

    private Student require(Long studentId) {
        return students.findById(studentId).orElseThrow(() -> new StudentNotFoundException(studentId));
    }

    private LocalDate today() {
        return LocalDate.ofInstant(clock.instant(), LIMA);
    }
}
