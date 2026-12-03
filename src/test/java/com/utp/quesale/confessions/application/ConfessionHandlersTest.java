package com.utp.quesale.confessions.application;

import com.utp.quesale.confessions.application.commands.PublishConfessionCommand;
import com.utp.quesale.confessions.application.commands.RemoveConfessionCommand;
import com.utp.quesale.confessions.application.commands.ReplyCommand;
import com.utp.quesale.confessions.application.commands.ReportContentCommand;
import com.utp.quesale.confessions.application.dtos.ConfessionDetailDto;
import com.utp.quesale.confessions.application.dtos.ConfessionDto;
import com.utp.quesale.confessions.application.handlers.commands.ConfessionCommandHandler;
import com.utp.quesale.confessions.application.handlers.queries.ConfessionQueryHandler;
import com.utp.quesale.confessions.application.queries.GetConfessionFeedQuery;
import com.utp.quesale.confessions.application.queries.GetConfessionQuery;
import com.utp.quesale.confessions.application.services.ConfessionAccess;
import com.utp.quesale.confessions.domain.aggregates.Confession;
import com.utp.quesale.confessions.domain.aggregates.ConfessionReply;
import com.utp.quesale.confessions.domain.aggregates.ContentReport;
import com.utp.quesale.confessions.domain.exceptions.AlreadyReportedException;
import com.utp.quesale.confessions.domain.exceptions.ConfessionNotFoundException;
import com.utp.quesale.confessions.domain.exceptions.ConfessionNotYoursException;
import com.utp.quesale.confessions.domain.exceptions.DailyLimitReachedException;
import com.utp.quesale.confessions.domain.exceptions.UnsafeConfessionException;
import com.utp.quesale.confessions.domain.repositories.ConfessionRepository;
import com.utp.quesale.confessions.domain.repositories.ContentReportRepository;
import com.utp.quesale.confessions.domain.repositories.ReplyRepository;
import com.utp.quesale.confessions.domain.valueobjects.ContentStatus;
import com.utp.quesale.confessions.domain.valueobjects.ReportReason;
import com.utp.quesale.confessions.domain.valueobjects.ReportTarget;
import com.utp.quesale.moderation.interfaces.acl.ModerationContextFacade;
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

class ConfessionHandlersTest {
    private static final Instant NOW = Instant.parse("2026-12-01T12:00:00Z");
    private static final String TEXT = "Me gusta alguien de mi salon de clases";

    private final Map<Long, Confession> store = new LinkedHashMap<>();
    private final Map<Long, ConfessionReply> replyStore = new LinkedHashMap<>();
    private final List<ContentReport> reportStore = new ArrayList<>();
    private final ModerationContextFacade moderation = mock(ModerationContextFacade.class);
    private final ProfilesContextFacade profiles = mock(ProfilesContextFacade.class);
    private boolean enabled = true;
    private final List<Object> published = new ArrayList<>();
    private long sequence = 0;

    private final FeatureFlags features = new FeatureFlags() {
        public boolean isEnabled(Feature feature) { return enabled; }
        public Map<String, Boolean> snapshot() { return Map.of(); }
    };
    private ConfessionCommandHandler commands;
    private ConfessionQueryHandler queries;

    @BeforeEach
    void setUp() {
        when(profiles.universityOfStudent(anyLong())).thenReturn(Optional.of(9L));
        when(profiles.firstNameOfStudent(anyLong())).thenAnswer(call -> Optional.of("Alumno" + call.getArgument(0)));
        ConfessionRepository confessions = new ConfessionRepository() {
            public Confession save(Confession c) {
                Confession saved = c.getId() != null ? c : new Confession(++sequence, c.getUniversityId(), c.getAuthorId(), c.getText(), c.getStatus(), c.getCreatedAt());
                store.put(saved.getId(), saved);
                return saved;
            }
            public Optional<Confession> findById(Long id) { return Optional.ofNullable(store.get(id)); }
            public List<Confession> findActive(Long university, int limit) {
                return store.values().stream().filter(c -> c.isActive() && c.getUniversityId().equals(university)).limit(limit).toList();
            }
            public long countByAuthorSince(Long authorId, Instant since) {
                return store.values().stream().filter(c -> c.isWrittenBy(authorId) && c.getCreatedAt().isAfter(since)).count();
            }
        };
        ReplyRepository replies = new ReplyRepository() {
            public ConfessionReply save(ConfessionReply r) {
                ConfessionReply saved = r.getId() != null ? r : new ConfessionReply(++sequence, r.getConfessionId(), r.getAuthorId(),
                        r.getText(), r.isRevealed(), r.getStatus(), r.getCreatedAt());
                replyStore.put(saved.getId(), saved);
                return saved;
            }
            public Optional<ConfessionReply> findById(Long id) { return Optional.ofNullable(replyStore.get(id)); }
            public List<ConfessionReply> findActiveByConfession(Long confessionId, int limit) {
                return replyStore.values().stream().filter(r -> r.getConfessionId().equals(confessionId)
                        && r.getStatus() == ContentStatus.ACTIVE).limit(limit).toList();
            }
            public Map<Long, Long> countActiveByConfessions(Collection<Long> ids) {
                Map<Long, Long> counts = new HashMap<>();
                replyStore.values().stream().filter(r -> ids.contains(r.getConfessionId()) && r.getStatus() == ContentStatus.ACTIVE)
                        .forEach(r -> counts.merge(r.getConfessionId(), 1L, Long::sum));
                return counts;
            }
        };
        ContentReportRepository reports = new ContentReportRepository() {
            public ContentReport save(ContentReport r) { reportStore.add(r); return r; }
            public boolean exists(ReportTarget t, Long id, Long reporter) {
                return reportStore.stream().anyMatch(r -> r.getTarget() == t && r.getTargetId().equals(id) && r.getReporterId().equals(reporter));
            }
            public long count(ReportTarget t, Long id) {
                return reportStore.stream().filter(r -> r.getTarget() == t && r.getTargetId().equals(id)).count();
            }
        };
        ConfessionAccess access = new ConfessionAccess(confessions, moderation, profiles, features);
        commands = new ConfessionCommandHandler(confessions, replies, reports, profiles, access, features, Clock.fixed(NOW, ZoneOffset.UTC), published::add);
        queries = new ConfessionQueryHandler(confessions, replies, access, moderation, profiles, features);
    }

    private Long publish(Long author) {
        return commands.publish(new PublishConfessionCommand(author, TEXT));
    }

    @Test
    @DisplayName("Con la funcion apagada nada esta disponible")
    void offWhenDisabled() {
        enabled = false;

        assertThrows(FeatureDisabledException.class, () -> publish(1L));
        assertThrows(FeatureDisabledException.class, () -> queries.handle(new GetConfessionFeedQuery(1L)));
        assertThrows(FeatureDisabledException.class, () -> queries.handle(new GetConfessionQuery(1L, 1L)));
    }

    @Test
    @DisplayName("Publica, rechaza texto inseguro y limita a tres por dia")
    void publishRules() {
        publish(1L);
        publish(1L);
        publish(1L);

        assertThrows(DailyLimitReachedException.class, () -> publish(1L));
        assertThrows(UnsafeConfessionException.class, () -> commands.publish(new PublishConfessionCommand(2L, "Eres una puta de verdad")));
    }

    @Test
    @DisplayName("El feed nunca muestra al autor: solo marca las propias y oculta lo de bloqueados y otras universidades")
    void feedIsAnonymousAndScoped() {
        publish(1L);
        publish(2L);
        publish(3L);
        when(moderation.isBlocked(4L, 3L)).thenReturn(true);
        when(profiles.universityOfStudent(5L)).thenReturn(Optional.of(77L));

        List<ConfessionDto> feed = queries.handle(new GetConfessionFeedQuery(4L));

        assertEquals(2, feed.size());
        assertTrue(feed.stream().noneMatch(ConfessionDto::mine));
        assertEquals(1, queries.handle(new GetConfessionFeedQuery(1L)).stream().filter(ConfessionDto::mine).count());
        assertTrue(queries.handle(new GetConfessionFeedQuery(5L)).isEmpty());
    }

    @Test
    @DisplayName("Las respuestas son anonimas y solo el autor puede revelarse con su nombre")
    void repliesAndReveal() {
        Long id = publish(1L);
        commands.reply(new ReplyCommand(id, 2L, "Animo, tu puedes", false));
        commands.reply(new ReplyCommand(id, 1L, "Soy yo, gracias a todos", true));
        commands.reply(new ReplyCommand(id, 1L, "Otra respuesta mia sin nombre", false));

        assertThrows(IllegalArgumentException.class, () -> commands.reply(new ReplyCommand(id, 2L, "Soy el autor", true)));
        ConfessionDetailDto asReader = queries.handle(new GetConfessionQuery(id, 3L));

        assertEquals(3, asReader.replies().size());
        assertNull(asReader.replies().get(0).revealedName());
        assertEquals("Alumno1", asReader.replies().get(1).revealedName());
        assertNull(asReader.replies().get(2).revealedName());
        assertTrue(asReader.replies().stream().noneMatch(r -> r.mine()));
        assertEquals(3, asReader.confession().replyCount());
        assertEquals(2, queries.handle(new GetConfessionQuery(id, 1L)).replies().stream().filter(r -> r.mine()).count());
        assertEquals(1, published.size());
        assertEquals(new com.utp.quesale.confessions.domain.events.ConfessionRepliedEvent(id, 1L, 2L, NOW), published.get(0));
    }

    @Test
    @DisplayName("Un bloqueado o de otra universidad no la abre; el autor la retira y deja de verse")
    void accessAndRemoval() {
        Long id = publish(1L);
        when(moderation.isBlocked(2L, 1L)).thenReturn(true);
        when(profiles.universityOfStudent(3L)).thenReturn(Optional.of(77L));

        assertThrows(ConfessionNotFoundException.class, () -> queries.handle(new GetConfessionQuery(id, 2L)));
        assertThrows(ConfessionNotFoundException.class, () -> queries.handle(new GetConfessionQuery(id, 3L)));
        assertThrows(ConfessionNotYoursException.class, () -> commands.remove(new RemoveConfessionCommand(id, 4L)));
        commands.remove(new RemoveConfessionCommand(id, 1L));
        assertThrows(ConfessionNotFoundException.class, () -> queries.handle(new GetConfessionQuery(id, 1L)));
    }

    @Test
    @DisplayName("Dos reportes distintos ocultan una confesion y tambien una respuesta; no se reporta lo propio ni dos veces")
    void strongModeration() {
        Long id = publish(1L);
        Long replyId = commands.reply(new ReplyCommand(id, 2L, "Respuesta ofensiva", false));

        assertThrows(IllegalArgumentException.class, () -> commands.report(new ReportContentCommand(ReportTarget.CONFESSION, id, 1L, ReportReason.SPAM)));
        assertThrows(IllegalArgumentException.class, () -> commands.report(new ReportContentCommand(ReportTarget.REPLY, replyId, 2L, ReportReason.SPAM)));
        commands.report(new ReportContentCommand(ReportTarget.REPLY, replyId, 3L, ReportReason.HARASSMENT));
        assertThrows(AlreadyReportedException.class, () -> commands.report(new ReportContentCommand(ReportTarget.REPLY, replyId, 3L, ReportReason.HATE)));
        commands.report(new ReportContentCommand(ReportTarget.REPLY, replyId, 4L, ReportReason.HATE));
        assertEquals(0, queries.handle(new GetConfessionQuery(id, 5L)).replies().size());

        commands.report(new ReportContentCommand(ReportTarget.CONFESSION, id, 3L, ReportReason.SEXUAL));
        commands.report(new ReportContentCommand(ReportTarget.CONFESSION, id, 4L, ReportReason.SEXUAL));
        assertEquals(ContentStatus.HIDDEN, store.get(id).getStatus());
        assertTrue(queries.handle(new GetConfessionFeedQuery(5L)).isEmpty());
    }
}
