package com.utp.quesale.chatextras.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.ForbiddenOperationException;

public class ChatNotAllowedException extends ForbiddenOperationException {
    public ChatNotAllowedException(String reason) {
        super(reason);
    }
}
