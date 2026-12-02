package com.utp.quesale.chatextras.domain.aggregates;

import com.utp.quesale.chatextras.domain.valueobjects.ReactionTarget;

import java.time.Instant;
import java.util.List;

public class ChatReaction {
    public static final List<String> EMOJIS = List.of("like", "love", "laugh", "wow", "sad", "fire");

    private final Long id;
    private final ReactionTarget target;
    private final Long targetId;
    private final Long reactorId;
    private final String emoji;
    private final Instant createdAt;

    public ChatReaction(Long id, ReactionTarget target, Long targetId, Long reactorId, String emoji, Instant createdAt) {
        if (target == null) throw new IllegalArgumentException("Target is required");
        if (targetId == null || targetId <= 0) throw new IllegalArgumentException("Target id must be positive");
        if (reactorId == null || reactorId <= 0) throw new IllegalArgumentException("Reactor id must be positive");
        if (emoji == null || !EMOJIS.contains(emoji)) throw new IllegalArgumentException("That reaction is not available");
        if (createdAt == null) throw new IllegalArgumentException("Created at is required");
        this.id = id;
        this.target = target;
        this.targetId = targetId;
        this.reactorId = reactorId;
        this.emoji = emoji;
        this.createdAt = createdAt;
    }

    public ChatReaction changedTo(String newEmoji, Instant now) {
        return new ChatReaction(id, target, targetId, reactorId, newEmoji, now);
    }

    public Long getId() { return id; }
    public ReactionTarget getTarget() { return target; }
    public Long getTargetId() { return targetId; }
    public Long getReactorId() { return reactorId; }
    public String getEmoji() { return emoji; }
    public Instant getCreatedAt() { return createdAt; }
}
