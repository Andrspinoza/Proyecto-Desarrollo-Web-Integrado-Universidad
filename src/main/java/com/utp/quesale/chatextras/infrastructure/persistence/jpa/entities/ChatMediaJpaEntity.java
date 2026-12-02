package com.utp.quesale.chatextras.infrastructure.persistence.jpa.entities;

import com.utp.quesale.chatextras.domain.valueobjects.MediaKind;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "chat_media", indexes = {
        @Index(name = "idx_chat_media_sender", columnList = "sender_id"),
        @Index(name = "idx_chat_media_recipient", columnList = "recipient_id")})
public class ChatMediaJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sender_id", nullable = false, foreignKey = @ForeignKey(name = "fk_chat_media_sender"))
    private StudentJpaEntity sender;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipient_id", nullable = false, foreignKey = @ForeignKey(name = "fk_chat_media_recipient"))
    private StudentJpaEntity recipient;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private MediaKind kind;

    @Column(name = "sticker_code", length = 20)
    private String stickerCode;

    @Column(name = "mime_type", length = 20)
    private String mimeType;

    @Basic(fetch = FetchType.LAZY)
    @JdbcTypeCode(SqlTypes.LONGVARBINARY)
    @Column(length = 1_048_576)
    private byte[] data;

    @Column(name = "seen_at")
    private Instant seenAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
