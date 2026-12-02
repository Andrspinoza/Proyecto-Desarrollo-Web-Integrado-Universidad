package com.utp.quesale.chatextras.application.handlers;

import com.utp.quesale.chatextras.application.dtos.ChatExtraEvent;
import com.utp.quesale.chatextras.application.dtos.ChatMediaDto;
import com.utp.quesale.chatextras.application.dtos.ReactionDto;
import com.utp.quesale.chatextras.application.services.ChatExtrasNotifier;
import com.utp.quesale.chatextras.domain.aggregates.ChatMedia;
import com.utp.quesale.chatextras.domain.aggregates.ChatReaction;
import com.utp.quesale.chatextras.domain.exceptions.ChatMediaNotFoundException;
import com.utp.quesale.chatextras.domain.exceptions.ChatNotAllowedException;
import com.utp.quesale.chatextras.domain.repositories.ChatMediaRepository;
import com.utp.quesale.chatextras.domain.repositories.ReactionRepository;
import com.utp.quesale.chatextras.domain.valueobjects.ReactionTarget;
import com.utp.quesale.connections.interfaces.acl.ConnectionsContextFacade;
import com.utp.quesale.messaging.interfaces.acl.MessagingContextFacade;
import com.utp.quesale.moderation.interfaces.acl.ModerationContextFacade;
import com.utp.quesale.shared.domain.features.Feature;
import com.utp.quesale.shared.domain.features.FeatureFlags;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class ChatExtrasHandler {
    public static final int HISTORY = 100;
    public static final int MAX_REACTION_TARGETS = 200;

    public record OpenedPhoto(byte[] data, String mimeType) {
    }

    public record AudioClip(byte[] data, String mimeType) {
    }

    private final ChatMediaRepository media;
    private final ReactionRepository reactions;
    private final MessagingContextFacade messaging;
    private final ConnectionsContextFacade connections;
    private final ModerationContextFacade moderation;
    private final ChatExtrasNotifier notifier;
    private final FeatureFlags features;
    private final Clock clock;

    public ChatExtrasHandler(ChatMediaRepository media, ReactionRepository reactions, MessagingContextFacade messaging,
                             ConnectionsContextFacade connections, ModerationContextFacade moderation,
                             ChatExtrasNotifier notifier, FeatureFlags features, Clock clock) {
        this.media = media;
        this.reactions = reactions;
        this.messaging = messaging;
        this.connections = connections;
        this.moderation = moderation;
        this.notifier = notifier;
        this.features = features;
        this.clock = clock;
    }

    @Transactional
    public ChatMediaDto sendSticker(Long senderId, Long recipientId, String code) {
        requireMayChat(senderId, recipientId);
        return deliver(ChatMedia.sticker(senderId, recipientId, code, clock.instant()));
    }

    @Transactional
    public ChatMediaDto sendVoice(Long senderId, Long recipientId, byte[] data) {
        requireMayChat(senderId, recipientId);
        return deliver(ChatMedia.voice(senderId, recipientId, data, clock.instant()));
    }

    @Transactional
    public ChatMediaDto sendPhotoOnce(Long senderId, Long recipientId, byte[] data) {
        requireMayChat(senderId, recipientId);
        return deliver(ChatMedia.photoOnce(senderId, recipientId, data, clock.instant()));
    }

    @Transactional
    public OpenedPhoto openPhoto(Long mediaId, Long viewerId) {
        features.require(Feature.CHAT_EXTRAS);
        ChatMedia item = media.findByIdForUpdate(mediaId).orElseThrow(() -> new ChatMediaNotFoundException(mediaId));
        if (!item.isParticipant(viewerId)) throw new ChatMediaNotFoundException(mediaId);
        requireMayChat(viewerId, item.otherThan(viewerId));
        byte[] bytes = item.viewOnce(viewerId, clock.instant());
        ChatMedia saved = media.save(item);
        notifier.notify(saved.getSenderId(), ChatExtraEvent.ofMedia(toDto(saved, saved.getSenderId())));
        return new OpenedPhoto(bytes, saved.getMimeType());
    }

    @Transactional(readOnly = true)
    public AudioClip listen(Long mediaId, Long viewerId) {
        features.require(Feature.CHAT_EXTRAS);
        ChatMedia item = media.findById(mediaId).orElseThrow(() -> new ChatMediaNotFoundException(mediaId));
        if (!item.isParticipant(viewerId)) throw new ChatMediaNotFoundException(mediaId);
        return new AudioClip(item.listen(viewerId), item.getMimeType());
    }

    @Transactional(readOnly = true)
    public List<ChatMediaDto> conversation(Long studentId, Long otherId) {
        features.require(Feature.CHAT_EXTRAS);
        return media.findBetween(studentId, otherId, HISTORY).stream().map(item -> toDto(item, studentId)).toList();
    }

    @Transactional
    public void react(ReactionTarget target, Long targetId, Long reactorId, String emoji) {
        features.require(Feature.CHAT_EXTRAS);
        Set<Long> participants = participantsOf(target, targetId)
                .orElseThrow(() -> new ChatMediaNotFoundException(targetId));
        if (!participants.contains(reactorId)) throw new ChatMediaNotFoundException(targetId);
        Long other = participants.stream().filter(id -> !id.equals(reactorId)).findFirst().orElse(reactorId);
        requireMayChat(reactorId, other);
        Optional<ChatReaction> existing = reactions.find(target, targetId, reactorId);
        ChatReaction result;
        if (existing.isPresent() && existing.get().getEmoji().equals(emoji)) {
            reactions.delete(existing.get().getId());
            notifier.notify(other, ChatExtraEvent.ofReaction(new ReactionDto(target, targetId, reactorId, null)));
            return;
        }
        if (existing.isPresent()) result = reactions.save(existing.get().changedTo(emoji, clock.instant()));
        else result = reactions.save(new ChatReaction(null, target, targetId, reactorId, emoji, clock.instant()));
        notifier.notify(other, ChatExtraEvent.ofReaction(toDto(result)));
    }

    @Transactional(readOnly = true)
    public List<ReactionDto> reactionsOf(ReactionTarget target, Collection<Long> ids, Long viewerId) {
        features.require(Feature.CHAT_EXTRAS);
        List<Long> allowed = new ArrayList<>();
        for (Long id : ids.stream().limit(MAX_REACTION_TARGETS).toList()) {
            if (participantsOf(target, id).map(p -> p.contains(viewerId)).orElse(false)) allowed.add(id);
        }
        return reactions.findByTargets(target, allowed).stream().map(ChatExtrasHandler::toDto).toList();
    }

    private Optional<Set<Long>> participantsOf(ReactionTarget target, Long id) {
        if (target == ReactionTarget.MESSAGE) return messaging.participantsOf(id);
        return media.findById(id).map(item -> Set.of(item.getSenderId(), item.getRecipientId()));
    }

    private ChatMediaDto deliver(ChatMedia item) {
        ChatMedia saved = media.save(item);
        notifier.notify(saved.getRecipientId(), ChatExtraEvent.ofMedia(toDto(saved, saved.getRecipientId())));
        return toDto(saved, saved.getSenderId());
    }

    private void requireMayChat(Long studentId, Long otherId) {
        features.require(Feature.CHAT_EXTRAS);
        if (studentId.equals(otherId)) throw new IllegalArgumentException("You cannot send this to yourself");
        if (!connections.areConnected(studentId, otherId)) throw new ChatNotAllowedException("You can only chat with your connections");
        if (moderation.isBlocked(studentId, otherId)) throw new ChatNotAllowedException("You cannot chat with this student");
    }

    private static ChatMediaDto toDto(ChatMedia item, Long viewerId) {
        return new ChatMediaDto(item.getId(), item.getSenderId(), item.getRecipientId(), item.getKind(), item.getStickerCode(),
                item.getSeenAt() != null, item.getSenderId().equals(viewerId), item.getCreatedAt());
    }

    private static ReactionDto toDto(ChatReaction reaction) {
        return new ReactionDto(reaction.getTarget(), reaction.getTargetId(), reaction.getReactorId(), reaction.getEmoji());
    }
}
