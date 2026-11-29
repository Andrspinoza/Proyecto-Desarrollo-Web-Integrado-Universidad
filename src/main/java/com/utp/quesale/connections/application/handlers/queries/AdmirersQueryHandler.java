package com.utp.quesale.connections.application.handlers.queries;

import com.utp.quesale.connections.application.dtos.AdmirerDto;
import com.utp.quesale.connections.application.dtos.AdmirersDto;
import com.utp.quesale.connections.application.services.AdmirersAccess;
import com.utp.quesale.connections.domain.aggregates.Connection;
import com.utp.quesale.connections.domain.repositories.ConnectionRepository;
import com.utp.quesale.connections.domain.services.TeaserRenderer;
import com.utp.quesale.profiles.interfaces.acl.ProfilesContextFacade;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class AdmirersQueryHandler {
    private final ConnectionRepository connections;
    private final AdmirersAccess access;
    private final ProfilesContextFacade profiles;
    private final TeaserRenderer teasers;

    public AdmirersQueryHandler(ConnectionRepository connections, AdmirersAccess access,
                                ProfilesContextFacade profiles, TeaserRenderer teasers) {
        this.connections = connections;
        this.access = access;
        this.profiles = profiles;
        this.teasers = teasers;
    }

    public AdmirersDto handle(Long studentId) {
        validate(studentId);
        List<Connection> received = connections.findAllReceivedByStudentId(studentId);
        if (!access.canSeeAdmirers(studentId)) return new AdmirersDto(received.size(), false, List.of());
        return new AdmirersDto(received.size(), true, received.stream()
                .map(connection -> new AdmirerDto(connection.getId(), connection.getRequesterId(),
                        profiles.firstNameOfStudent(connection.getRequesterId()).orElse(null), connection.getCreatedAt()))
                .toList());
    }

    public Optional<byte[]> teaser(Long studentId, int index) {
        validate(studentId);
        List<Connection> received = connections.findAllReceivedByStudentId(studentId);
        if (index < 0 || index >= received.size()) return Optional.empty();
        return profiles.photoOfStudent(received.get(index).getRequesterId()).flatMap(teasers::render);
    }

    private static void validate(Long studentId) {
        if (studentId == null || studentId <= 0) throw new IllegalArgumentException("Student id must be positive");
    }
}
