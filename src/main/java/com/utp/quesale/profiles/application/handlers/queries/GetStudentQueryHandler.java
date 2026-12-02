package com.utp.quesale.profiles.application.handlers.queries;

import com.utp.quesale.connections.interfaces.acl.ConnectionsContextFacade;
import com.utp.quesale.iam.interfaces.acl.IamContextFacade;
import com.utp.quesale.profiles.application.assemblers.ProfilesDtoAssembler;
import com.utp.quesale.profiles.application.dtos.StudentDto;
import com.utp.quesale.profiles.application.exceptions.StudentNotFoundException;
import com.utp.quesale.profiles.application.queries.GetStudentQuery;
import com.utp.quesale.profiles.domain.aggregates.Student;
import com.utp.quesale.profiles.domain.repositories.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.ZoneId;

@Service
@Transactional(readOnly = true)
public class GetStudentQueryHandler {
    private final StudentRepository repository;
    private final ConnectionsContextFacade connections;
    private final IamContextFacade iam;

    public GetStudentQueryHandler(StudentRepository repository, ConnectionsContextFacade connections) {
        this(repository, connections, null);
    }

    @Autowired
    public GetStudentQueryHandler(StudentRepository repository, ConnectionsContextFacade connections, IamContextFacade iam) {
        this.repository = repository;
        this.connections = connections;
        this.iam = iam;
    }

    private boolean differentAgeGroups(Student student, Long viewerId) {
        LocalDate today = LocalDate.now(ZoneId.of("America/Lima"));
        return repository.findById(viewerId).map(viewer -> !viewer.sameAgeGroupAs(student, today)).orElse(true);
    }

    public StudentDto handle(GetStudentQuery query) {
        if (query.studentId() == null || query.studentId() <= 0
                || query.viewerStudentId() == null || query.viewerStudentId() <= 0)
            throw new IllegalArgumentException("Student and viewer ids must be positive");
        Student student = repository.findById(query.studentId())
                .orElseThrow(() -> new StudentNotFoundException(query.studentId()));
        if (student.getId().equals(query.viewerStudentId())) return ProfilesDtoAssembler.toOwnDto(student);
        if (iam != null && iam.isDeactivated(student.getId())) throw new StudentNotFoundException(student.getId());
        if (iam != null && differentAgeGroups(student, query.viewerStudentId())) throw new StudentNotFoundException(student.getId());
        if (student.isVisibleTo(query.viewerStudentId(), false)) return ProfilesDtoAssembler.toDto(student);
        boolean connected = student.getProfile() != null
                && connections.areConnected(query.viewerStudentId(), student.getId());
        return student.isVisibleTo(query.viewerStudentId(), connected)
                ? ProfilesDtoAssembler.toDto(student) : ProfilesDtoAssembler.toReducedDto(student);
    }
}
