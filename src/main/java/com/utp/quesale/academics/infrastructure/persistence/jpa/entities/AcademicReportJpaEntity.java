package com.utp.quesale.academics.infrastructure.persistence.jpa.entities;

import com.utp.quesale.academics.domain.valueobjects.ReportReason;
import com.utp.quesale.academics.domain.valueobjects.ReportTarget;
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
@Table(name = "academic_reports",
        uniqueConstraints = @UniqueConstraint(name = "uk_academic_report", columnNames = {"target", "target_id", "reporter_id"}))
public class AcademicReportJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ReportTarget target;

    @Column(name = "target_id", nullable = false)
    private Long targetId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reporter_id", nullable = false, foreignKey = @ForeignKey(name = "fk_academic_report_reporter"))
    private StudentJpaEntity reporter;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private ReportReason reason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
