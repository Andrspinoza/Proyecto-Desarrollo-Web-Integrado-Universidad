package com.utp.quesale.profiles.infrastructure.seeding;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class StudentBirthDateBackfill implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(StudentBirthDateBackfill.class);

    private final JdbcTemplate jdbc;

    public StudentBirthDateBackfill(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) {
        int updated = jdbc.update("""
                UPDATE students SET birth_date = (SELECT p.birth_date FROM profiles p WHERE p.student_id = students.id)
                WHERE birth_date IS NULL
                  AND EXISTS (SELECT 1 FROM profiles p WHERE p.student_id = students.id AND p.birth_date IS NOT NULL)""");
        if (updated > 0) log.info("Fecha de nacimiento copiada del perfil a {} estudiantes", updated);
    }
}
