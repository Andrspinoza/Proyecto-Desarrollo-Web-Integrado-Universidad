package com.utp.quesale.iam.interfaces.resources;

import com.utp.quesale.iam.application.dtos.AccountDeletionStatusDto;

import java.time.Instant;

public record AccountDeletionStatusResource(boolean pending, Instant scheduledFor) {
    public static AccountDeletionStatusResource from(AccountDeletionStatusDto dto) {
        return new AccountDeletionStatusResource(dto.pending(), dto.scheduledFor());
    }
}
