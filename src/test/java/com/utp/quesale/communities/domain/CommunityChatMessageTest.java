package com.utp.quesale.communities.domain;

import com.utp.quesale.communities.domain.aggregates.Community;
import com.utp.quesale.communities.domain.aggregates.CommunityChatMessage;
import com.utp.quesale.communities.domain.events.CommunityChatMessageSentEvent;
import com.utp.quesale.communities.domain.entities.Membership;
import com.utp.quesale.communities.domain.exceptions.NotMemberException;
import com.utp.quesale.communities.domain.valueobjects.MemberRole;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CommunityChatMessageTest {

    private static final Instant NOW = Instant.parse("2026-11-30T12:00:00Z");

    private Community savedCommunity() {
        Community community = new Community(5L, 1L, "Ajedrez", null, 10L, NOW,
                List.of(new Membership(10L, MemberRole.ADMIN)));
        community.join(11L);
        return community;
    }

    @Test
    @DisplayName("Un miembro escribe en el chat de su comunidad")
    void memberSendsMessage() {
        CommunityChatMessage message = savedCommunity().sendChatMessage(11L, "  ¿Quién juega hoy?  ");

        assertEquals(5L, message.getCommunityId());
        assertEquals(11L, message.getAuthorId());
        assertEquals("¿Quién juega hoy?", message.getContent());
    }

    @Test
    @DisplayName("Quien no es miembro no puede escribir en el chat")
    void nonMemberCannotSend() {
        assertThrows(NotMemberException.class, () -> savedCommunity().sendChatMessage(99L, "Hola"));
    }

    @Test
    @DisplayName("El mensaje no puede estar vacío ni pasar de 500 caracteres")
    void validatesContent() {
        Community community = savedCommunity();
        assertThrows(IllegalArgumentException.class, () -> community.sendChatMessage(10L, "   "));
        assertThrows(IllegalArgumentException.class, () -> community.sendChatMessage(10L, "a".repeat(501)));
        assertEquals(500, community.sendChatMessage(10L, "a".repeat(500)).getContent().length());
    }

    @Test
    @DisplayName("Al marcarlo como enviado registra el evento para todos los miembros")
    void markAsSentRegistersEvent() {
        CommunityChatMessage saved = new CommunityChatMessage(7L, 5L, 10L, "Hola", NOW);

        saved.markAsSent(List.of(10L, 11L));

        List<Object> events = saved.pullDomainEvents();
        assertEquals(1, events.size());
        CommunityChatMessageSentEvent event = (CommunityChatMessageSentEvent) events.get(0);
        assertEquals(7L, event.messageId());
        assertEquals(List.of(10L, 11L), event.recipientIds());
    }

    @Test
    @DisplayName("No se puede anunciar un mensaje que no se guardó")
    void cannotMarkUnsavedMessage() {
        CommunityChatMessage unsaved = new CommunityChatMessage(5L, 10L, "Hola");
        assertThrows(IllegalStateException.class, () -> unsaved.markAsSent(List.of(10L)));
    }
}
