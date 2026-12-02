package com.utp.quesale.chatextras.infrastructure.persistence.jpa.entities;

import com.utp.quesale.chatextras.domain.valueobjects.ReactionTarget;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "chat_reactions",
        uniqueConstraints = @UniqueConstraint(name = "uk_chat_reaction", columnNames = {"target", "target_id", "reactor_id"}))
public class ChatReactionJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ReactionTarget target;

    @Column(name = "target_id", nullable = false)
    private Long targetId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reactor_id", nullable = false, foreignKey = @ForeignKey(name = "fk_chat_reaction_reactor"))
    private StudentJpaEntity reactor;

    @Column(nullable = false, length = 10)
    private String emoji;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
