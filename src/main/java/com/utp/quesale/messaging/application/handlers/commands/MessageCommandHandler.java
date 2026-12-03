package com.utp.quesale.messaging.application.handlers.commands;

import com.utp.quesale.connections.interfaces.acl.ConnectionsContextFacade;
import com.utp.quesale.messaging.application.assemblers.MessagingDtoAssembler;
import com.utp.quesale.messaging.application.commands.DeleteMessageCommand;
import com.utp.quesale.messaging.application.commands.SendMessageCommand;
import com.utp.quesale.messaging.application.dtos.MessageDto;
import com.utp.quesale.messaging.domain.aggregates.Message;
import com.utp.quesale.messaging.domain.exceptions.ConversationBlockedException;
import com.utp.quesale.messaging.domain.exceptions.MessageNotFoundException;
import com.utp.quesale.messaging.domain.exceptions.StudentsNotConnectedException;
import com.utp.quesale.messaging.domain.repositories.MessageRepository;
import com.utp.quesale.moderation.interfaces.acl.ModerationContextFacade;
import com.utp.quesale.shared.domain.events.DomainEventDispatcher;
import com.utp.quesale.shared.domain.features.Feature;
import com.utp.quesale.shared.domain.features.FeatureFlags;
import com.utp.quesale.subscriptions.interfaces.acl.SubscriptionsContextFacade;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class MessageCommandHandler {

    private final MessageRepository messageRepository;
    private final ConnectionsContextFacade connections;
    private final ModerationContextFacade moderation;
    private final DomainEventDispatcher events;
    private final SubscriptionsContextFacade subscriptions;
    private final FeatureFlags features;
    private final Clock clock;

    public MessageCommandHandler(MessageRepository messageRepository, ConnectionsContextFacade connections,
                                 ModerationContextFacade moderation, DomainEventDispatcher events,
                                 SubscriptionsContextFacade subscriptions, FeatureFlags features, Clock clock) {
        this.messageRepository = messageRepository;
        this.connections = connections;
        this.moderation = moderation;
        this.events = events;
        this.subscriptions = subscriptions;
        this.features = features;
        this.clock = clock;
    }

    @Transactional
    public MessageDto handle(SendMessageCommand command) {
        Message message = new Message(command.senderId(), command.recipientId(), command.content());
        if (!connections.areConnected(command.senderId(), command.recipientId()))
            throw new StudentsNotConnectedException(command.senderId(), command.recipientId());
        if (moderation.isBlocked(command.senderId(), command.recipientId()))
            throw new ConversationBlockedException(command.senderId(), command.recipientId());
        Message saved = messageRepository.save(message);
        saved.markAsSent();
        events.dispatch(saved);
        return MessagingDtoAssembler.toDto(saved);
    }

    @Transactional
    public void handle(DeleteMessageCommand command) {
        features.require(Feature.MESSAGE_DELETION);
        Message message = messageRepository.findById(command.messageId())
                .orElseThrow(() -> new MessageNotFoundException(command.messageId()));
        if (subscriptions.deletesMessagesWithoutTrace(command.requesterId())) {
            message.deleteWithoutTrace(command.requesterId(), clock.instant());
            messageRepository.delete(message.getId());
        } else {
            message.deleteLeavingTrace(command.requesterId(), clock.instant());
            messageRepository.save(message);
        }
        events.dispatch(message);
    }
}
