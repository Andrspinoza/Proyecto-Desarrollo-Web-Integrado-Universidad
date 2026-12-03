package com.utp.quesale.messaging.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.ResourceNotFoundException;

public class MessageNotFoundException extends ResourceNotFoundException {
    public MessageNotFoundException(Long messageId) {
        super("Message %s not found".formatted(messageId));
    }
}
