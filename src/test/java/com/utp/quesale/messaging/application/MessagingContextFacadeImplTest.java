package com.utp.quesale.messaging.application;

import com.utp.quesale.messaging.application.acl.MessagingContextFacadeImpl;
import com.utp.quesale.messaging.domain.aggregates.Message;
import com.utp.quesale.messaging.domain.repositories.MessageRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MessagingContextFacadeImplTest {
    private final MessageRepository messages = mock(MessageRepository.class);
    private final MessagingContextFacadeImpl facade = new MessagingContextFacadeImpl(messages);

    @Test
    @DisplayName("Devuelve quienes participan en un mensaje y vacio si no existe o el id es invalido")
    void participants() {
        when(messages.findById(7L)).thenReturn(Optional.of(new Message(1L, 2L, "Hola")));
        when(messages.findById(8L)).thenReturn(Optional.empty());

        assertEquals(Optional.of(Set.of(1L, 2L)), facade.participantsOf(7L));
        assertTrue(facade.participantsOf(8L).isEmpty());
        assertTrue(facade.participantsOf(0L).isEmpty());
        assertTrue(facade.participantsOf(null).isEmpty());
    }
}
