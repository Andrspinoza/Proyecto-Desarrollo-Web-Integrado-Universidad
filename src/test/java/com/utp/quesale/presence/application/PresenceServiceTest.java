package com.utp.quesale.presence.application;

import com.utp.quesale.connections.interfaces.acl.ConnectionsContextFacade;
import com.utp.quesale.moderation.interfaces.acl.ModerationContextFacade;
import com.utp.quesale.presence.domain.model.StudentPresence;
import com.utp.quesale.presence.domain.repositories.PresenceRepository;
import org.junit.jupiter.api.Test;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PresenceServiceTest {
    private static final Instant NOW = Instant.parse("2026-12-03T12:00:00Z");
    private final PresenceRepository repository = mock(PresenceRepository.class);
    private final ConnectionsContextFacade connections = mock(ConnectionsContextFacade.class);
    private final ModerationContextFacade moderation = mock(ModerationContextFacade.class);
    private final PresenceService service = new PresenceService(repository, connections, moderation, Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void onlyShowsAcceptedUnblockedConnections() {
        when(connections.areConnected(1L, 2L)).thenReturn(true);
        when(connections.areConnected(1L, 3L)).thenReturn(true);
        when(moderation.isBlocked(1L, 3L)).thenReturn(true);
        when(repository.findByStudentIds(List.of(2L))).thenReturn(List.of(new StudentPresence(2L, NOW.minusSeconds(119))));
        var result = service.get(1L, List.of(2L, 3L, 4L, 1L));
        assertEquals(1, result.size());
        assertEquals(2L, result.getFirst().studentId());
        assertTrue(result.getFirst().online());
        verify(repository).findByStudentIds(List.of(2L));
    }

    @Test
    void stalePresenceIsOfflineAndRequestHasLimit() {
        when(connections.areConnected(1L, 2L)).thenReturn(true);
        when(repository.findByStudentIds(List.of(2L))).thenReturn(List.of(new StudentPresence(2L, NOW.minusSeconds(120))));
        assertFalse(service.get(1L, List.of(2L)).getFirst().online());
        assertThrows(IllegalArgumentException.class, () -> service.get(1L, java.util.Collections.nCopies(51, 2L)));
    }
}
