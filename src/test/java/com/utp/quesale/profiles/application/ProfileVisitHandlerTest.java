package com.utp.quesale.profiles.application;

import com.utp.quesale.moderation.interfaces.acl.ModerationContextFacade;
import com.utp.quesale.profiles.application.dtos.ProfileVisitorsDto;
import com.utp.quesale.profiles.application.handlers.commands.ProfileVisitHandler;
import com.utp.quesale.profiles.domain.aggregates.ProfileVisit;
import com.utp.quesale.profiles.domain.repositories.ProfileVisitRepository;
import com.utp.quesale.profiles.domain.repositories.StudentRepository;
import com.utp.quesale.subscriptions.interfaces.acl.SubscriptionsContextFacade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProfileVisitHandlerTest {
    private static final Instant NOW = Instant.parse("2026-12-01T12:00:00Z");

    private final List<ProfileVisit> saved = new ArrayList<>();
    private final StudentRepository students = mock(StudentRepository.class);
    private final ModerationContextFacade moderation = mock(ModerationContextFacade.class);
    private final SubscriptionsContextFacade subscriptions = mock(SubscriptionsContextFacade.class);
    private ProfileVisitRepository repository;

    @BeforeEach
    void setUp() {
        when(students.existsById(anyLong())).thenReturn(true);
        repository = new ProfileVisitRepository() {
            public ProfileVisit save(ProfileVisit visit) {
                saved.removeIf(v -> v.getViewerId().equals(visit.getViewerId()) && v.getViewedId().equals(visit.getViewedId()));
                saved.add(visit);
                return visit;
            }

            public Optional<ProfileVisit> find(Long viewerId, Long viewedId) {
                return saved.stream().filter(v -> v.getViewerId().equals(viewerId) && v.getViewedId().equals(viewedId)).findFirst();
            }

            public List<ProfileVisit> findByViewedId(Long viewedId) {
                return saved.stream().filter(v -> v.getViewedId().equals(viewedId)).toList();
            }
        };
    }

    private ProfileVisitHandler at(Instant instant) {
        return new ProfileVisitHandler(repository, students, moderation, subscriptions, Clock.fixed(instant, ZoneOffset.UTC));
    }

    @Test
    @DisplayName("Cuenta cada visita separada por más de diez minutos y no cuenta la propia")
    void countsSeparateVisits() {
        at(NOW).register(2L, 1L);
        at(NOW.plusSeconds(60)).register(2L, 1L);
        at(NOW.plusSeconds(3600)).register(2L, 1L);
        at(NOW).register(3L, 1L);
        at(NOW).register(1L, 1L);
        when(subscriptions.seesWhoLikesYou(1L)).thenReturn(true);

        ProfileVisitorsDto dto = at(NOW).visitorsOf(1L);

        assertEquals(2, dto.people());
        assertEquals(3, dto.total());
        assertFalse(dto.locked());
        assertEquals(2, dto.visitors().stream().filter(v -> v.studentId().equals(2L)).findFirst().orElseThrow().times());
    }

    @Test
    @DisplayName("En el plan gratis se ven las cantidades pero no quiénes")
    void freePlanHidesVisitors() {
        at(NOW).register(2L, 1L);

        ProfileVisitorsDto dto = at(NOW).visitorsOf(1L);

        assertTrue(dto.locked());
        assertEquals(1, dto.people());
        assertTrue(dto.visitors().isEmpty());
    }

    @Test
    @DisplayName("No registra ni muestra visitas entre estudiantes bloqueados")
    void ignoresBlockedStudents() {
        when(moderation.isBlocked(2L, 1L)).thenReturn(true);
        at(NOW).register(2L, 1L);

        assertTrue(saved.isEmpty());
    }
}
