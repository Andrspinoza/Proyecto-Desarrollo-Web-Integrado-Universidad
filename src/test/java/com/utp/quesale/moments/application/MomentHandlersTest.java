package com.utp.quesale.moments.application;

import com.utp.quesale.connections.interfaces.acl.ConnectionsContextFacade;
import com.utp.quesale.moderation.interfaces.acl.ModerationContextFacade;
import com.utp.quesale.moments.application.commands.DeleteMomentCommand;
import com.utp.quesale.moments.application.commands.PostMomentCommand;
import com.utp.quesale.moments.application.commands.RegisterMomentViewCommand;
import com.utp.quesale.moments.application.dtos.MomentDto;
import com.utp.quesale.moments.application.dtos.MomentViewersDto;
import com.utp.quesale.moments.application.handlers.commands.MomentCommandHandler;
import com.utp.quesale.moments.application.handlers.commands.PurgeExpiredMomentsHandler;
import com.utp.quesale.moments.application.handlers.queries.GetMomentFeedQueryHandler;
import com.utp.quesale.moments.application.handlers.queries.GetMomentPhotoQueryHandler;
import com.utp.quesale.moments.application.handlers.queries.GetMomentViewersQueryHandler;
import com.utp.quesale.moments.application.queries.GetMomentFeedQuery;
import com.utp.quesale.moments.application.queries.GetMomentPhotoQuery;
import com.utp.quesale.moments.application.queries.GetMomentViewersQuery;
import com.utp.quesale.moments.application.services.MomentVisibility;
import com.utp.quesale.moments.domain.aggregates.Moment;
import com.utp.quesale.moments.domain.aggregates.MomentView;
import com.utp.quesale.moments.domain.exceptions.MomentAuthorNotFoundException;
import com.utp.quesale.moments.domain.exceptions.MomentNotFoundException;
import com.utp.quesale.moments.domain.exceptions.MomentNotYoursException;
import com.utp.quesale.moments.domain.exceptions.TooManyActiveMomentsException;
import com.utp.quesale.moments.domain.repositories.MomentPhotoRepository;
import com.utp.quesale.moments.domain.repositories.MomentRepository;
import com.utp.quesale.moments.domain.repositories.MomentViewRepository;
import com.utp.quesale.moments.domain.valueobjects.MomentPhoto;
import com.utp.quesale.profiles.interfaces.acl.ProfilesContextFacade;
import com.utp.quesale.shared.domain.features.Feature;
import com.utp.quesale.shared.domain.features.FeatureDisabledException;
import com.utp.quesale.shared.domain.features.FeatureFlags;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MomentHandlersTest {
    private static final Instant NOW = Instant.parse("2026-12-01T12:00:00Z");
    private static final byte[] PNG = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 9};

    private final Map<Long, Moment> momentStore = new LinkedHashMap<>();
    private final Map<Long, MomentPhoto> photoStore = new HashMap<>();
    private final List<MomentView> viewStore = new ArrayList<>();
    private final ModerationContextFacade moderation = mock(ModerationContextFacade.class);
    private final ConnectionsContextFacade connections = mock(ConnectionsContextFacade.class);
    private final ProfilesContextFacade profiles = mock(ProfilesContextFacade.class);
    private boolean enabled = true;
    private long sequence = 0;
    private Instant now = NOW;

    private final FeatureFlags features = new FeatureFlags() {
        public boolean isEnabled(Feature feature) { return enabled; }
        public Map<String, Boolean> snapshot() { return Map.of(); }
    };
    private final Clock clock = new Clock() {
        public java.time.ZoneId getZone() { return ZoneOffset.UTC; }
        public Clock withZone(java.time.ZoneId zone) { return this; }
        public Instant instant() { return now; }
    };

    private MomentRepository moments;
    private MomentPhotoRepository photos;
    private MomentViewRepository views;
    private MomentVisibility visibility;
    private MomentCommandHandler commands;

    @BeforeEach
    void setUp() {
        when(profiles.existsStudent(anyLong())).thenReturn(true);
        when(profiles.firstNameOfStudent(anyLong())).thenAnswer(call -> Optional.of("Alumno" + call.getArgument(0)));
        moments = new MomentRepository() {
            public Moment save(Moment moment) {
                Moment saved = new Moment(++sequence, moment.getAuthorId(), moment.getText(), moment.hasPhoto(),
                        moment.getCreatedAt(), moment.getExpiresAt());
                momentStore.put(saved.getId(), saved);
                return saved;
            }
            public Optional<Moment> findById(Long id) { return Optional.ofNullable(momentStore.get(id)); }
            public List<Moment> findActive(Instant at, int limit) {
                return momentStore.values().stream().filter(m -> m.isActiveAt(at))
                        .sorted(Comparator.comparing(Moment::getCreatedAt).reversed()).limit(limit).toList();
            }
            public long countActiveByAuthor(Long authorId, Instant at) {
                return momentStore.values().stream().filter(m -> m.isAuthoredBy(authorId) && m.isActiveAt(at)).count();
            }
            public void delete(Long momentId) { momentStore.remove(momentId); }
            public int deleteExpired(Instant at) {
                int before = momentStore.size();
                momentStore.values().removeIf(m -> !m.isActiveAt(at));
                return before - momentStore.size();
            }
        };
        photos = new MomentPhotoRepository() {
            public void save(Long momentId, MomentPhoto photo) { photoStore.put(momentId, photo); }
            public Optional<MomentPhoto> findByMomentId(Long momentId) { return Optional.ofNullable(photoStore.get(momentId)); }
        };
        views = new MomentViewRepository() {
            public MomentView save(MomentView view) {
                viewStore.removeIf(v -> v.getMomentId().equals(view.getMomentId()) && v.getViewerId().equals(view.getViewerId()));
                viewStore.add(view);
                return view;
            }
            public Optional<MomentView> find(Long momentId, Long viewerId) {
                return viewStore.stream().filter(v -> v.getMomentId().equals(momentId) && v.getViewerId().equals(viewerId)).findFirst();
            }
            public List<MomentView> findByMomentId(Long momentId) {
                return viewStore.stream().filter(v -> v.getMomentId().equals(momentId)).toList();
            }
            public Set<Long> momentIdsViewedBy(Long viewerId, Collection<Long> ids) {
                Set<Long> seen = new HashSet<>();
                viewStore.stream().filter(v -> v.getViewerId().equals(viewerId) && ids.contains(v.getMomentId()))
                        .forEach(v -> seen.add(v.getMomentId()));
                return seen;
            }
        };
        visibility = new MomentVisibility(moments, moderation, features, clock);
        commands = new MomentCommandHandler(moments, photos, views, profiles, visibility, features, clock);
    }

    @Test
    @DisplayName("Con la función apagada ninguna operación está disponible")
    void everythingFailsWhenFeatureIsOff() {
        enabled = false;

        assertThrows(FeatureDisabledException.class, () -> commands.post(new PostMomentCommand(1L, "Hola", null)));
        assertThrows(FeatureDisabledException.class, () -> commands.delete(new DeleteMomentCommand(1L, 1L)));
        assertThrows(FeatureDisabledException.class, () -> commands.registerView(new RegisterMomentViewCommand(1L, 2L)));
        assertThrows(FeatureDisabledException.class, () -> feed().handle(new GetMomentFeedQuery(1L)));
    }

    @Test
    @DisplayName("Publica un momento de texto y uno de foto con su imagen guardada")
    void postsTextAndPhotoMoments() {
        Long text = commands.post(new PostMomentCommand(1L, "Estudiando en la biblioteca", null));
        Long photo = commands.post(new PostMomentCommand(1L, null, PNG));

        assertFalse(momentStore.get(text).hasPhoto());
        assertTrue(momentStore.get(photo).hasPhoto());
        assertEquals("image/png", photoStore.get(photo).contentType());
        assertFalse(photoStore.containsKey(text));
    }

    @Test
    @DisplayName("Rechaza un momento vacío, una imagen inválida, un autor inexistente y el undécimo activo")
    void rejectsInvalidPosts() {
        assertThrows(IllegalArgumentException.class, () -> commands.post(new PostMomentCommand(1L, "  ", null)));
        assertThrows(IllegalArgumentException.class, () -> commands.post(new PostMomentCommand(1L, null, new byte[]{1, 2})));
        when(profiles.existsStudent(99L)).thenReturn(false);
        assertThrows(MomentAuthorNotFoundException.class, () -> commands.post(new PostMomentCommand(99L, "Hola", null)));
        for (int i = 0; i < MomentCommandHandler.MAX_ACTIVE_PER_AUTHOR; i++) commands.post(new PostMomentCommand(1L, "m" + i, null));
        assertThrows(TooManyActiveMomentsException.class, () -> commands.post(new PostMomentCommand(1L, "extra", null)));
    }

    @Test
    @DisplayName("Solo el autor borra su momento")
    void onlyAuthorDeletes() {
        Long id = commands.post(new PostMomentCommand(1L, "Hola", null));

        assertThrows(MomentNotYoursException.class, () -> commands.delete(new DeleteMomentCommand(id, 2L)));
        commands.delete(new DeleteMomentCommand(id, 1L));
        assertTrue(momentStore.isEmpty());
        assertThrows(MomentNotFoundException.class, () -> commands.delete(new DeleteMomentCommand(id, 1L)));
    }

    @Test
    @DisplayName("El dueño ve quién la vio y cuántas veces; su propia vista no cuenta")
    void ownerSeesWhoViewedAndHowManyTimes() {
        Long id = commands.post(new PostMomentCommand(1L, "Hola", null));

        commands.registerView(new RegisterMomentViewCommand(id, 2L));
        now = NOW.plusSeconds(60);
        commands.registerView(new RegisterMomentViewCommand(id, 2L));
        now = NOW.plusSeconds(3600);
        commands.registerView(new RegisterMomentViewCommand(id, 2L));
        commands.registerView(new RegisterMomentViewCommand(id, 3L));
        commands.registerView(new RegisterMomentViewCommand(id, 1L));
        MomentViewersDto dto = viewers().handle(new GetMomentViewersQuery(id, 1L));

        assertEquals(2, dto.people());
        assertEquals(3, dto.total());
        assertEquals(2, dto.viewers().stream().filter(v -> v.studentId().equals(2L)).findFirst().orElseThrow().times());
        assertThrows(MomentNotYoursException.class, () -> viewers().handle(new GetMomentViewersQuery(id, 2L)));
    }

    @Test
    @DisplayName("Quien fue bloqueado no la ve, no puede registrar vista ni descargar la foto, y no aparece entre los que la vieron")
    void blockedStudentsCannotSeeIt() {
        Long id = commands.post(new PostMomentCommand(1L, null, PNG));
        commands.registerView(new RegisterMomentViewCommand(id, 2L));
        when(moderation.isBlocked(2L, 1L)).thenReturn(true);
        when(moderation.isBlocked(1L, 2L)).thenReturn(true);

        assertThrows(MomentNotFoundException.class, () -> commands.registerView(new RegisterMomentViewCommand(id, 2L)));
        assertThrows(MomentNotFoundException.class, () -> photo().handle(new GetMomentPhotoQuery(id, 2L)));
        assertTrue(feed().handle(new GetMomentFeedQuery(2L)).isEmpty());
        assertEquals(0, viewers().handle(new GetMomentViewersQuery(id, 1L)).people());
        assertNotNull(photo().handle(new GetMomentPhotoQuery(id, 1L)));
    }

    @Test
    @DisplayName("A las 24 horas el momento deja de verse y la limpieza lo borra")
    void expiresAfterTwentyFourHours() {
        Long id = commands.post(new PostMomentCommand(1L, null, PNG));
        assertEquals(1, feed().handle(new GetMomentFeedQuery(2L)).size());

        now = NOW.plusSeconds(86_400);

        assertTrue(feed().handle(new GetMomentFeedQuery(2L)).isEmpty());
        assertThrows(MomentNotFoundException.class, () -> photo().handle(new GetMomentPhotoQuery(id, 2L)));
        assertThrows(MomentNotFoundException.class, () -> commands.registerView(new RegisterMomentViewCommand(id, 2L)));
        assertEquals(1, new PurgeExpiredMomentsHandler(moments, clock).purge());
        assertTrue(momentStore.isEmpty());
    }

    @Test
    @DisplayName("El feed pone primero las mías, luego las de mis conexiones, y marca las que ya vi")
    void feedPutsConnectionsOnTop() {
        when(connections.areConnected(1L, 3L)).thenReturn(true);
        commands.post(new PostMomentCommand(2L, "Desconocido", null));
        now = NOW.plusSeconds(10);
        Long connected = commands.post(new PostMomentCommand(3L, "Conexión", null));
        now = NOW.plusSeconds(20);
        commands.post(new PostMomentCommand(1L, "Mío", null));
        now = NOW.plusSeconds(30);
        commands.registerView(new RegisterMomentViewCommand(connected, 1L));

        List<MomentDto> feed = feed().handle(new GetMomentFeedQuery(1L));

        assertEquals(List.of("Mío", "Conexión", "Desconocido"), feed.stream().map(MomentDto::text).toList());
        assertTrue(feed.get(0).mine());
        assertTrue(feed.get(1).fromConnection());
        assertTrue(feed.get(1).seenByMe());
        assertFalse(feed.get(2).fromConnection());
        assertFalse(feed.get(2).seenByMe());
        assertEquals("Alumno3", feed.get(1).authorName());
    }

    private GetMomentFeedQueryHandler feed() {
        return new GetMomentFeedQueryHandler(moments, views, connections, moderation, profiles, features, clock);
    }

    private GetMomentViewersQueryHandler viewers() {
        return new GetMomentViewersQueryHandler(visibility, views, moderation, profiles);
    }

    private GetMomentPhotoQueryHandler photo() {
        return new GetMomentPhotoQueryHandler(visibility, photos);
    }
}
