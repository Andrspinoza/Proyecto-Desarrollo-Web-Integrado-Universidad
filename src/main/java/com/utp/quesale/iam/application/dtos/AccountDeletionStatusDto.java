package com.utp.quesale.iam.application.dtos;

import java.time.Instant;

public record AccountDeletionStatusDto(boolean pending, Instant scheduledFor) {
}
