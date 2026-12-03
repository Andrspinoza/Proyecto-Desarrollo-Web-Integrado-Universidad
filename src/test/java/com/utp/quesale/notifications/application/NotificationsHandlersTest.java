package com.utp.quesale.notifications.application;

import com.utp.quesale.connections.domain.events.ConnectionRequestedEvent;
import com.utp.quesale.games.domain.events.GameUpdatedEvent;
import com.utp.quesale.games.domain.valueobjects.GameStatus;
import com.utp.quesale.games.domain.valueobjects.GameType;
import com.utp.quesale.messaging.domain.events.MessageSentEvent;
import com.utp.quesale.notifications.application.eventhandlers.ActivityNotificationsHandler;
import com.utp.quesale.notifications.application.handlers.NotificationsHandler;
import com.utp.quesale.notifications.application.services.NotificationRecorder;
import com.utp.quesale.notifications.domain.aggregates.Notification;
import com.utp.quesale.notifications.domain.repositories.NotificationRepository;
import com.utp.quesale.notifications.domain.valueobjects.NotificationKind;
import com.utp.quesale.profiles.domain.events.ProfileViewedEvent;
import com.utp.quesale.profiles.interfaces.acl.ProfilesContextFacade;
import com.utp.quesale.subscriptions.interfaces.acl.SubscriptionsContextFacade;
import com.utp.quesale.confessions.domain.events.ConfessionRepliedEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class NotificationsHandlersTest {
    private static final Instant NOW = Instant.parse("2026-12-03T12:00:00Z");

    private final Map<Long, Notification> store = new LinkedHashMap<>();
    private final ProfilesContextFacade profiles = mock(ProfilesContextFacade.class);
    private final SubscriptionsContextFacade subscriptions = mock(SubscriptionsContextFacade.class);
    private final SimpMessagingTemplate messaging = mock(SimpMessagingTemplate.class);
    private long sequence = 0;
    private ActivityNotificationsHandler events;
    private NotificationsHandler handler;

    @BeforeEach
    void setUp() {
        when(profiles.firstNameOfStudent(anyLong())).thenAnswer(call -> Optional.of("Ana" + call.getArgument(0)));
        NotificationRepository repository = new NotificationRepository() {
            public Notification save(Notification n) {
                Notification saved = n.getId() != null ? n : new Notification(++sequence, n.getRecipientId(), n.getKind(),
                        n.getActorId(), n.getReferenceId(), n.getCount(), n.isRead(), n.getCreatedAt());
                store.put(saved.getId(), saved);
                return saved;
            }
            public Optional<Notification> findById(Long id) { return Optional.ofNullable(store.get(id)); }
            public List<Notification> findRecent(Long recipient, int limit) {
                return store.values().stream().filter(n -> n.getRecipientId().equals(recipient))
                        .sorted(Comparator.comparing(Notification::getCreatedAt).reversed()).limit(limit).toList();
            }
            public long countUnread(Long recipient) {
                return store.values().stream().filter(n -> n.getRecipientId().equals(recipient) && !n.isRead()).count();
            }
            public void markAllRead(Long recipient) {
                store.values().stream().filter(n -> n.getRecipientId().equals(recipient)).forEach(Notification::markRead);
            }
        };
        NotificationRecorder recorder = new NotificationRecorder(repository, messaging, Clock.fixed(NOW, ZoneOffset.UTC));
        events = new ActivityNotificationsHandler(recorder);
        handler = new NotificationsHandler(repository, profiles, subscriptions);
    }

    @Test
    @DisplayName("Solicitudes, mensajes, juegos y respuestas llegan como avisos; los mensajes de la misma persona se agrupan")
    void recordsActivity() {
        events.on(new ConnectionRequestedEvent(5L, 2L, 1L, NOW));
        events.on(new MessageSentEvent(7L, 2L, 1L, "hola", NOW));
        events.on(new MessageSentEvent(8L, 2L, 1L, "otra vez", NOW));
        events.on(new GameUpdatedEvent(9L, GameType.CHESS, 2L, 1L, GameStatus.ACTIVE, "x", 1L, null, NOW));
        events.on(new GameUpdatedEvent(9L, GameType.CHESS, 2L, 1L, GameStatus.FINISHED, "x", null, 2L, NOW));
        events.on(new ConfessionRepliedEvent(3L, 1L, 2L, NOW));

        NotificationsHandler.InboxDto inbox = handler.inbox(1L);

        assertEquals(4, inbox.unread());
        assertEquals(2, inbox.items().stream().filter(i -> i.kind() == NotificationKind.MESSAGE).findFirst().orElseThrow().count());
        NotificationsHandler.NotificationDto reply = inbox.items().stream().filter(i -> i.kind() == NotificationKind.CONFESSION_REPLY).findFirst().orElseThrow();
        assertNull(reply.actorId());
        assertTrue(reply.blurred());
        assertEquals("Ana2", inbox.items().stream().filter(i -> i.kind() == NotificationKind.CONNECTION_REQUEST).findFirst().orElseThrow().actorName());
        verify(messaging, atLeastOnce()).convertAndSendToUser(eq("1"), eq("/queue/notifications"), any(Object.class));
    }

    @Test
    @DisplayName("En el plan gratis la visita al perfil sale borrosa con solo la inicial; con Premium se ve quién fue")
    void profileViewsAreBlurredForFree() {
        events.on(new ProfileViewedEvent(2L, 1L, NOW));
        when(subscriptions.seesWhoLikesYou(1L)).thenReturn(false);

        NotificationsHandler.NotificationDto free = handler.inbox(1L).items().get(0);
        assertTrue(free.blurred());
        assertNull(free.actorId());
        assertEquals("A…", free.actorName());

        when(subscriptions.seesWhoLikesYou(1L)).thenReturn(true);
        NotificationsHandler.NotificationDto premium = handler.inbox(1L).items().get(0);
        assertFalse(premium.blurred());
        assertEquals(2L, premium.actorId());
    }

    @Test
    @DisplayName("Marcar leídos uno o todos; nadie marca avisos ajenos")
    void markRead() {
        events.on(new ConnectionRequestedEvent(5L, 2L, 1L, NOW));
        events.on(new ConnectionRequestedEvent(6L, 3L, 1L, NOW));
        Long first = handler.inbox(1L).items().get(0).id();

        assertThrows(NotificationsHandler.NotificationNotFoundException.class, () -> handler.markRead(2L, first));
        handler.markRead(1L, first);
        assertEquals(1, handler.inbox(1L).unread());
        handler.markAllRead(1L);
        assertEquals(0, handler.inbox(1L).unread());
    }
}
