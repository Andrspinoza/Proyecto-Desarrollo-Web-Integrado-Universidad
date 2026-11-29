package com.utp.quesale.connections.application;

import com.utp.quesale.connections.application.dtos.AdmirersDto;
import com.utp.quesale.connections.application.handlers.queries.AdmirersQueryHandler;
import com.utp.quesale.connections.domain.aggregates.Connection;
import com.utp.quesale.profiles.interfaces.acl.ProfilesContextFacade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class AdmirersQueryHandlerTest {
    private static final byte[] PHOTO = {1, 2, 3};
    private static final byte[] TEASER = {9};

    private final AtomicBoolean paid = new AtomicBoolean(false);
    private InMemoryConnectionRepository repository;
    private AdmirersQueryHandler handler;

    @BeforeEach
    void setUp() {
        repository = new InMemoryConnectionRepository();
        ProfilesContextFacade profiles = new ProfilesContextFacade() {
            public boolean existsStudent(Long id) { return true; }
            public Optional<Long> studentIdOfAccount(Long id) { return Optional.empty(); }
            public Optional<Long> universityOfStudent(Long id) { return Optional.of(1L); }
            public Optional<String> firstNameOfStudent(Long id) { return Optional.of("Nombre" + id); }
            public Optional<byte[]> photoOfStudent(Long id) { return id == 21L ? Optional.of(PHOTO) : Optional.empty(); }
        };
        handler = new AdmirersQueryHandler(repository, studentId -> paid.get(), profiles,
                photo -> photo == PHOTO ? Optional.of(TEASER) : Optional.empty());
        repository.save(new Connection(21L, 5L));
        repository.save(new Connection(22L, 5L));
        repository.save(new Connection(5L, 23L));
    }

    @Test
    @DisplayName("En FREE solo se ve cuántas personas te enviaron solicitud")
    void freeSeesOnlyTheCount() {
        AdmirersDto dto = handler.handle(5L);
        assertEquals(2, dto.count());
        assertFalse(dto.unlocked());
        assertTrue(dto.admirers().isEmpty());
    }

    @Test
    @DisplayName("Con un plan de pago se ve quiénes son")
    void paidSeesWho() {
        paid.set(true);
        AdmirersDto dto = handler.handle(5L);
        assertTrue(dto.unlocked());
        assertEquals(2, dto.admirers().size());
        assertTrue(dto.admirers().stream().anyMatch(item -> item.studentId().equals(21L) && "Nombre21".equals(item.firstName())));
    }

    @Test
    @DisplayName("La miniatura sale de la foto de quien envió la solicitud y no existe fuera de rango")
    void teaserComesFromTheRequesterPhoto() {
        int withPhoto = handler.handle(5L).count() == 2 && repository.findAllReceivedByStudentId(5L).get(0).getRequesterId() == 21L ? 0 : 1;
        assertArrayEquals(TEASER, handler.teaser(5L, withPhoto).orElseThrow());
        assertTrue(handler.teaser(5L, 1 - withPhoto).isEmpty());
        assertTrue(handler.teaser(5L, 2).isEmpty());
        assertTrue(handler.teaser(5L, -1).isEmpty());
    }
}
