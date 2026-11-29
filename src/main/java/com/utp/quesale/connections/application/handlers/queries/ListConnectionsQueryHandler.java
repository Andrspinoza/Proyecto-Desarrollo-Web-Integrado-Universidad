package com.utp.quesale.connections.application.handlers.queries;

import com.utp.quesale.connections.application.assemblers.ConnectionsDtoAssembler;
import com.utp.quesale.connections.application.dtos.ConnectionDto;
import com.utp.quesale.connections.application.queries.ListConnectionsQuery;
import com.utp.quesale.connections.application.services.AdmirersAccess;
import com.utp.quesale.connections.domain.aggregates.Connection;
import com.utp.quesale.connections.domain.exceptions.ConnectionOperationForbiddenException;
import com.utp.quesale.connections.domain.valueobjects.ConnectionStatus;
import com.utp.quesale.connections.domain.repositories.ConnectionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ListConnectionsQueryHandler {

    private final ConnectionRepository connectionRepository;
    private final AdmirersAccess admirers;

    public ListConnectionsQueryHandler(ConnectionRepository connectionRepository, AdmirersAccess admirers) {
        this.connectionRepository = connectionRepository;
        this.admirers = admirers;
    }

    public List<ConnectionDto> handle(ListConnectionsQuery query) {
        boolean seesAdmirers = admirers.canSeeAdmirers(query.studentId());
        List<Connection> found = query.status() == null
                ? connectionRepository.findAllByStudentId(query.studentId())
                : connectionRepository.findAllByStudentIdAndStatus(query.studentId(), query.status());
        return found.stream()
                .filter(connection -> seesAdmirers || !isPendingFor(connection, query.studentId()))
                .map(ConnectionsDtoAssembler::toDto)
                .toList();
    }

    public List<ConnectionDto> handleReceived(Long studentId) {
        if (!admirers.canSeeAdmirers(studentId))
            throw new ConnectionOperationForbiddenException("A paid plan is required to see who sent you a request");
        return connectionRepository.findAllReceivedByStudentId(studentId).stream()
                .map(ConnectionsDtoAssembler::toDto)
                .toList();
    }

    public List<ConnectionDto> handleSent(Long studentId) {
        return connectionRepository.findAllSentByStudentId(studentId).stream()
                .map(ConnectionsDtoAssembler::toDto)
                .toList();
    }

    private static boolean isPendingFor(Connection connection, Long studentId) {
        return connection.getStatus() == ConnectionStatus.PENDING && connection.getRecipientId().equals(studentId);
    }
}
