package com.utp.quesale.profiles.application.handlers.queries;

import com.utp.quesale.iam.interfaces.acl.IamContextFacade;
import com.utp.quesale.moderation.interfaces.acl.ModerationContextFacade;
import com.utp.quesale.profiles.application.exceptions.StudentNotFoundException;
import com.utp.quesale.profiles.domain.repositories.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Locale;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Autowired;

@Service
@Transactional(readOnly = true)
public class DiscoverStudentsQueryHandler {
    private final StudentRepository students;
    private final ModerationContextFacade moderation;
    private final IamContextFacade iam;

    public record Result(Long id, String firstName, String lastName) {}

    private final Clock clock;

    public DiscoverStudentsQueryHandler(StudentRepository students, ModerationContextFacade moderation, IamContextFacade iam) {
        this(students, moderation, iam, Clock.systemUTC());
    }

    @Autowired
    public DiscoverStudentsQueryHandler(StudentRepository students, ModerationContextFacade moderation, IamContextFacade iam,
                                        Clock clock) {
        this.students = students;
        this.moderation = moderation;
        this.iam = iam;
        this.clock = clock;
    }

    public List<Result> handle(Long viewerId, String query) {
        if (viewerId == null || viewerId <= 0) throw new IllegalArgumentException("Student id must be positive");
        var viewer = students.findById(viewerId).orElseThrow(() -> new StudentNotFoundException(viewerId));
        LocalDate today = LocalDate.ofInstant(clock.instant(), ZoneId.of("America/Lima"));
        String term = query == null ? "" : query.strip();
        if (term.length() > 100) throw new IllegalArgumentException("Search term is too long");
        String[] words = normalize(term).isEmpty() ? new String[0] : normalize(term).split(" ");
        return students.findAll().stream()
                .filter(student -> !student.getId().equals(viewerId))
                .filter(student -> matches(student.getFullName().firstName() + " " + student.getFullName().lastName(), words))
                .filter(student -> iam.isEmailVerified(student.getId()))
                .filter(student -> !iam.isDeactivated(student.getId()))
                .filter(student -> student.sameAgeGroupAs(viewer, today))
                .filter(student -> !moderation.isBlocked(viewerId, student.getId()))
                .sorted(java.util.Comparator.comparing((com.utp.quesale.profiles.domain.aggregates.Student s) ->
                        !normalize(s.getFullName().firstName() + " " + s.getFullName().lastName()).startsWith(words.length == 0 ? "" : words[0])))
                .limit(50)
                .map(student -> new Result(student.getId(), student.getFullName().firstName(), student.getFullName().lastName()))
                .toList();
    }

    private static String normalize(String text) {
        return java.text.Normalizer.normalize(text, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("\\s+", " ")
                .strip();
    }

    private static boolean matches(String fullName, String[] words) {
        String name = normalize(fullName);
        for (String word : words) {
            if (!name.contains(word)) return false;
        }
        return true;
    }
}
