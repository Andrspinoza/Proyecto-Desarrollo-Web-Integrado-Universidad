package com.utp.quesale.communities.application;

import com.utp.quesale.communities.application.commands.CreateCommunityCommand;
import com.utp.quesale.communities.application.commands.JoinCommunityCommand;
import com.utp.quesale.communities.application.commands.SendCommunityChatMessageCommand;
import com.utp.quesale.communities.application.dtos.CommunityChatMessageDto;
import com.utp.quesale.communities.application.handlers.commands.CommunityChatCommandHandler;
import com.utp.quesale.communities.application.handlers.commands.CommunityCommandHandler;
import com.utp.quesale.communities.application.handlers.queries.ListCommunityChatQueryHandler;
import com.utp.quesale.communities.application.queries.ListCommunityChatQuery;
import com.utp.quesale.communities.domain.aggregates.CommunityChatMessage;
import com.utp.quesale.communities.domain.events.CommunityChatMessageSentEvent;
import com.utp.quesale.communities.domain.exceptions.CommunityNotFoundException;
import com.utp.quesale.communities.domain.exceptions.NotMemberException;
import com.utp.quesale.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CommunityChatHandlersTest {

    private static final Long UTP = 1L;
    private static final Long CREATOR = 10L;
    private static final Long MEMBER = 11L;
    private static final Long OUTSIDER = 12L;

    private final InMemoryCommunityRepository communities = new InMemoryCommunityRepository();
    private final InMemoryCommunityChatMessageRepository chat = new InMemoryCommunityChatMessageRepository();
    private final FakeProfilesContextFacade profiles = new FakeProfilesContextFacade();
    private final List<AbstractDomainAggregateRoot<?>> dispatched = new ArrayList<>();
    private final CommunityCommandHandler communityHandler =
            new CommunityCommandHandler(communities, new InMemoryCommunityPostRepository(), profiles, aggregate -> {});
    private final CommunityChatCommandHandler chatHandler = new CommunityChatCommandHandler(communities, chat, dispatched::add);
    private final ListCommunityChatQueryHandler historyHandler = new ListCommunityChatQueryHandler(communities, chat);
    private Long communityId;

    @BeforeEach
    void createCommunityWithTwoMembers() {
        profiles.register(CREATOR, UTP);
        profiles.register(MEMBER, UTP);
        profiles.register(OUTSIDER, UTP);
        communityId = communityHandler.handle(new CreateCommunityCommand(CREATOR, "Ajedrez", null)).id();
        communityHandler.handle(new JoinCommunityCommand(communityId, MEMBER));
    }

    @Test
    @DisplayName("Enviar guarda el mensaje y lo anuncia a todos los miembros")
    void sendSavesAndAnnouncesToAllMembers() {
        CommunityChatMessageDto sent = chatHandler.handle(new SendCommunityChatMessageCommand(communityId, MEMBER, "Hola"));

        assertNotNull(sent.id());
        assertEquals(MEMBER, sent.authorId());
        assertEquals(1, dispatched.size());
        CommunityChatMessageSentEvent event = (CommunityChatMessageSentEvent) dispatched.get(0).pullDomainEvents().get(0);
        assertEquals(sent.id(), event.messageId());
        assertEquals(List.of(CREATOR, MEMBER), event.recipientIds());
    }

    @Test
    @DisplayName("Quien no es miembro no puede enviar ni leer el chat")
    void outsiderCannotSendOrRead() {
        assertThrows(NotMemberException.class,
                () -> chatHandler.handle(new SendCommunityChatMessageCommand(communityId, OUTSIDER, "Hola")));
        assertThrows(NotMemberException.class,
                () -> historyHandler.handle(new ListCommunityChatQuery(communityId, OUTSIDER)));
        assertTrue(dispatched.isEmpty());
    }

    @Test
    @DisplayName("Una comunidad que no existe responde no encontrada")
    void unknownCommunityIsNotFound() {
        assertThrows(CommunityNotFoundException.class,
                () -> chatHandler.handle(new SendCommunityChatMessageCommand(999L, MEMBER, "Hola")));
        assertThrows(CommunityNotFoundException.class,
                () -> historyHandler.handle(new ListCommunityChatQuery(999L, MEMBER)));
    }

    @Test
    @DisplayName("El historial trae los últimos 100 mensajes del más antiguo al más reciente")
    void historyReturnsLatestHundredOldestFirst() {
        Instant start = Instant.parse("2026-11-30T12:00:00Z");
        for (int i = 1; i <= 105; i++)
            chat.save(new CommunityChatMessage(null, communityId, CREATOR, "m" + i, start.plusSeconds(i)));

        List<CommunityChatMessageDto> history = historyHandler.handle(new ListCommunityChatQuery(communityId, MEMBER));

        assertEquals(100, history.size());
        assertEquals("m6", history.get(0).content());
        assertEquals("m105", history.get(99).content());
    }
}
