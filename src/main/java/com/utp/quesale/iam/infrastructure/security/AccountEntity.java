package com.utp.quesale.iam.infrastructure.security;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "auth_accounts", uniqueConstraints = {
        @UniqueConstraint(name = "uk_auth_email", columnNames = "email"),
        @UniqueConstraint(name = "uk_auth_student", columnNames = "student_id")})
public class AccountEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, length = 120) private String email;
    @Column(name = "password_hash", nullable = false, length = 100) private String passwordHash;
    @Column(name = "student_id", nullable = false) private Long studentId;
    @Column(name = "terms_version", length = 20) private String termsVersion;
    @Column(name = "terms_accepted_at") private Instant termsAcceptedAt;
    protected AccountEntity() {}
    public AccountEntity(String email, String passwordHash, Long studentId) {
        this.email = email; this.passwordHash = passwordHash; this.studentId = studentId;
    }
    public void changePasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public void acceptTerms(String version, Instant at) { this.termsVersion = version; this.termsAcceptedAt = at; }
    public String getTermsVersion() { return termsVersion; }
    public Instant getTermsAcceptedAt() { return termsAcceptedAt; }
    public String getPasswordHash() { return passwordHash; }
    public String getEmail() { return email; }
    public Long getStudentId() { return studentId; }
}
