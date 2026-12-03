package com.utp.quesale.presence.infrastructure.persistence;

import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "student_presence")
public class StudentPresenceEntity {
    @Id
    @Column(name = "student_id")
    private Long studentId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", foreignKey = @ForeignKey(name = "fk_presence_student"))
    private StudentJpaEntity student;

    @Column(name = "last_seen_at", nullable = false)
    private Instant lastSeenAt;

    protected StudentPresenceEntity() {}
    public StudentPresenceEntity(StudentJpaEntity student, Instant lastSeenAt) { this.student = student; this.lastSeenAt = lastSeenAt; }
    public Long getStudentId() { return studentId; }
    public Instant getLastSeenAt() { return lastSeenAt; }
    public void setLastSeenAt(Instant lastSeenAt) { this.lastSeenAt = lastSeenAt; }
}
