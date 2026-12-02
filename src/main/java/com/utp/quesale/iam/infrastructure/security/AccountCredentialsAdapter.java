package com.utp.quesale.iam.infrastructure.security;

import com.utp.quesale.iam.domain.services.AccountCredentials;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class AccountCredentialsAdapter implements AccountCredentials {
    private final AccountJpaRepository accounts;
    private final BCryptPasswordEncoder passwords = new BCryptPasswordEncoder();

    public AccountCredentialsAdapter(AccountJpaRepository accounts) {
        this.accounts = accounts;
    }

    @Override
    public boolean passwordMatches(Long studentId, String rawPassword) {
        if (rawPassword == null || rawPassword.isEmpty() || rawPassword.length() > 72) return false;
        return accounts.findByStudentId(studentId)
                .map(account -> passwords.matches(rawPassword, account.getPasswordHash()))
                .orElse(false);
    }

    @Override
    public Optional<String> emailOf(Long studentId) {
        return accounts.findByStudentId(studentId).map(AccountEntity::getEmail);
    }
}
