package com.utp.quesale.chatextras.domain.aggregates;

import com.utp.quesale.chatextras.domain.exceptions.ChatNotAllowedException;
import com.utp.quesale.chatextras.domain.exceptions.PhotoAlreadyViewedException;
import com.utp.quesale.chatextras.domain.services.MediaSniffer;
import com.utp.quesale.chatextras.domain.valueobjects.MediaKind;

import java.time.Instant;
import java.util.List;

public class ChatMedia {
    public static final int MAX_BYTES = 1_048_576;
    public static final List<String> STICKERS = List.of("wave", "party", "cool", "love", "laugh", "cry", "fire", "study",
            "coffee", "thumbs", "think", "sleep");

    private final Long id;
    private final Long senderId;
    private final Long recipientId;
    private final MediaKind kind;
    private final String stickerCode;
    private final String mimeType;
    private byte[] data;
    private Instant seenAt;
    private final Instant createdAt;

    public ChatMedia(Long id, Long senderId, Long recipientId, MediaKind kind, String stickerCode, String mimeType,
                     byte[] data, Instant seenAt, Instant createdAt) {
        if (senderId == null || senderId <= 0) throw new IllegalArgumentException("Sender id must be positive");
        if (recipientId == null || recipientId <= 0) throw new IllegalArgumentException("Recipient id must be positive");
        if (senderId.equals(recipientId)) throw new IllegalArgumentException("You cannot send this to yourself");
        if (kind == null || createdAt == null) throw new IllegalArgumentException("Kind and date are required");
        if (kind == MediaKind.STICKER && (stickerCode == null || !STICKERS.contains(stickerCode)))
            throw new IllegalArgumentException("Unknown sticker");
        if (kind != MediaKind.STICKER && (mimeType == null || mimeType.isBlank())) throw new IllegalArgumentException("Mime type is required");
        if (data != null && data.length > MAX_BYTES) throw new IllegalArgumentException("The file must be at most 1 MB");
        this.id = id;
        this.senderId = senderId;
        this.recipientId = recipientId;
        this.kind = kind;
        this.stickerCode = stickerCode;
        this.mimeType = mimeType;
        this.data = data;
        this.seenAt = seenAt;
        this.createdAt = createdAt;
    }

    public static ChatMedia sticker(Long senderId, Long recipientId, String code, Instant now) {
        return new ChatMedia(null, senderId, recipientId, MediaKind.STICKER, code, null, null, null, now);
    }

    public static ChatMedia voice(Long senderId, Long recipientId, byte[] data, Instant now) {
        byte[] bytes = requireData(data);
        return new ChatMedia(null, senderId, recipientId, MediaKind.VOICE, null, MediaSniffer.audio(bytes), bytes, null, now);
    }

    public static ChatMedia photoOnce(Long senderId, Long recipientId, byte[] data, Instant now) {
        byte[] bytes = requireData(data);
        return new ChatMedia(null, senderId, recipientId, MediaKind.PHOTO_ONCE, null, MediaSniffer.image(bytes), bytes, null, now);
    }

    public byte[] listen(Long viewerId) {
        if (kind != MediaKind.VOICE) throw new IllegalStateException("This item is not a voice note");
        requireParticipant(viewerId);
        return data;
    }

    public byte[] viewOnce(Long viewerId, Instant now) {
        if (kind != MediaKind.PHOTO_ONCE) throw new IllegalStateException("This item is not a view-once photo");
        if (!recipientId.equals(viewerId)) throw new ChatNotAllowedException("Only the recipient can open this photo");
        if (seenAt != null || data == null) throw new PhotoAlreadyViewedException();
        byte[] photo = data;
        data = null;
        seenAt = now;
        return photo;
    }

    public boolean isParticipant(Long studentId) {
        return senderId.equals(studentId) || recipientId.equals(studentId);
    }

    public Long otherThan(Long studentId) {
        return senderId.equals(studentId) ? recipientId : senderId;
    }

    private void requireParticipant(Long studentId) {
        if (!isParticipant(studentId)) throw new ChatNotAllowedException("You are not part of this conversation");
    }

    private static byte[] requireData(byte[] data) {
        if (data == null || data.length == 0) throw new IllegalArgumentException("The file is empty");
        if (data.length > MAX_BYTES) throw new IllegalArgumentException("The file must be at most 1 MB");
        return data;
    }

    public Long getId() { return id; }
    public Long getSenderId() { return senderId; }
    public Long getRecipientId() { return recipientId; }
    public MediaKind getKind() { return kind; }
    public String getStickerCode() { return stickerCode; }
    public String getMimeType() { return mimeType; }
    public byte[] getData() { return data; }
    public Instant getSeenAt() { return seenAt; }
    public Instant getCreatedAt() { return createdAt; }
}
