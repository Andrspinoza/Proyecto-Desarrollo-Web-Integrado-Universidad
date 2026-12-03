package com.utp.quesale.messaging.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.ForbiddenOperationException;

public class MessageNotYoursException extends ForbiddenOperationException {
    public MessageNotYoursException(Long messageId) {
        super("Only the sender can delete message %s".formatted(messageId));
    }
}
