package com.utp.quesale.messaging.application.acl;

import com.utp.quesale.messaging.domain.repositories.MessageRepository;
import com.utp.quesale.messaging.interfaces.acl.MessagingContextFacade;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Set;

@Service
public class MessagingContextFacadeImpl implements MessagingContextFacade {
    private final MessageRepository messages;

    public MessagingContextFacadeImpl(MessageRepository messages) {
        this.messages = messages;
    }

    @Override
    public Optional<Set<Long>> participantsOf(Long messageId) {
        if (messageId == null || messageId <= 0) return Optional.empty();
        return messages.findById(messageId).map(message -> Set.of(message.getSenderId(), message.getRecipientId()));
    }
}
