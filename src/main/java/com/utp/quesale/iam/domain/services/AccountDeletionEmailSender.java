package com.utp.quesale.iam.domain.services;

import java.time.Instant;

public interface AccountDeletionEmailSender {
    void sendScheduled(String toEmail, Instant scheduledFor);

    void sendCode(String toEmail, String code);
}
