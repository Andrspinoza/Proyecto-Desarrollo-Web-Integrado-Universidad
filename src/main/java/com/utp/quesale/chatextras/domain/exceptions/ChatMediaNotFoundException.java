package com.utp.quesale.chatextras.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.ResourceNotFoundException;

public class ChatMediaNotFoundException extends ResourceNotFoundException {
    public ChatMediaNotFoundException(Long id) {
        super("Chat item not found: " + id);
    }
}
