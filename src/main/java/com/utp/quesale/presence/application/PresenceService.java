package com.utp.quesale.presence.application;

import com.utp.quesale.connections.interfaces.acl.ConnectionsContextFacade;
import com.utp.quesale.moderation.interfaces.acl.ModerationContextFacade;
import com.utp.quesale.presence.domain.model.StudentPresence;
import com.utp.quesale.presence.domain.repositories.PresenceRepository;
import org.springframework.stereotype.Service;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class PresenceService {
    private final PresenceRepository repository;
    private final ConnectionsContextFacade connections;
    private final ModerationContextFacade moderation;
    private final Clock clock;

    public PresenceService(PresenceRepository repository, ConnectionsContextFacade connections,
                           ModerationContextFacade moderation, Clock clock) {
        this.repository = repository;
        this.connections = connections;
        this.moderation = moderation;
        this.clock = clock;
    }

    public record PresenceResult(Long studentId, boolean online, Instant lastSeenAt) {}

    public void ping(Long studentId) { repository.ping(studentId, clock.instant()); }

    public List<PresenceResult> get(Long viewer, List<Long> requestedIds) {
        if (requestedIds == null || requestedIds.size() > 50 || requestedIds.stream().anyMatch(id -> id == null || id <= 0))
            throw new IllegalArgumentException("Provide up to 50 valid student ids");
        List<Long> allowed = requestedIds.stream().distinct()
                .filter(id -> !id.equals(viewer) && connections.areConnected(viewer, id) && !moderation.isBlocked(viewer, id)).toList();
        Map<Long, StudentPresence> found = repository.findByStudentIds(allowed).stream()
                .collect(Collectors.toMap(StudentPresence::studentId, Function.identity()));
        Instant now = clock.instant();
        return allowed.stream().map(id -> {
            StudentPresence presence = found.get(id);
            return new PresenceResult(id, presence != null && presence.onlineAt(now), presence == null ? null : presence.lastSeenAt());
        }).toList();
    }
}
