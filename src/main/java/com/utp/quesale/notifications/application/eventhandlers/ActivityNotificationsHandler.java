package com.utp.quesale.notifications.application.eventhandlers;

import com.utp.quesale.confessions.domain.events.ConfessionRepliedEvent;
import com.utp.quesale.connections.domain.events.ConnectionAcceptedEvent;
import com.utp.quesale.connections.domain.events.ConnectionRequestedEvent;
import com.utp.quesale.games.domain.events.GameUpdatedEvent;
import com.utp.quesale.games.domain.valueobjects.GameStatus;
import com.utp.quesale.meetups.domain.events.ParticipationInvitedEvent;
import com.utp.quesale.meetups.domain.events.ParticipationRequestedEvent;
import com.utp.quesale.messaging.domain.events.MessageSentEvent;
import com.utp.quesale.notifications.application.services.NotificationRecorder;
import com.utp.quesale.notifications.domain.valueobjects.NotificationKind;
import com.utp.quesale.profiles.domain.events.ProfileViewedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class ActivityNotificationsHandler {
    private final NotificationRecorder recorder;

    public ActivityNotificationsHandler(NotificationRecorder recorder) {
        this.recorder = recorder;
    }

    @EventListener
    public void on(ConnectionRequestedEvent event) {
        recorder.record(event.recipientId(), NotificationKind.CONNECTION_REQUEST, event.requesterId(), event.connectionId());
    }

    @EventListener
    public void on(ConnectionAcceptedEvent event) {
        recorder.record(event.requesterId(), NotificationKind.MATCH, event.recipientId(), event.connectionId());
    }

    @EventListener
    public void on(MessageSentEvent event) {
        recorder.record(event.recipientId(), NotificationKind.MESSAGE, event.senderId(), null);
    }

    @EventListener
    public void on(ParticipationInvitedEvent event) {
        recorder.record(event.studentId(), NotificationKind.MEETUP_INVITATION, event.organizerId(), event.meetupId());
    }

    @EventListener
    public void on(ParticipationRequestedEvent event) {
        recorder.record(event.organizerId(), NotificationKind.MEETUP_REQUEST, event.studentId(), event.meetupId());
    }

    @EventListener
    public void on(GameUpdatedEvent event) {
        if (event.status() != GameStatus.ACTIVE || event.turnPlayerId() == null) return;
        Long other = event.turnPlayerId().equals(event.playerOneId()) ? event.playerTwoId() : event.playerOneId();
        recorder.record(event.turnPlayerId(), NotificationKind.GAME_TURN, other, event.gameId());
    }

    @EventListener
    public void on(ConfessionRepliedEvent event) {
        recorder.record(event.authorId(), NotificationKind.CONFESSION_REPLY, event.replierId(), event.confessionId());
    }

    @EventListener
    public void on(ProfileViewedEvent event) {
        recorder.record(event.viewedId(), NotificationKind.PROFILE_VIEW, event.viewerId(), null);
    }
}
