package com.utp.quesale.moments.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.ResourceNotFoundException;

public class MomentAuthorNotFoundException extends ResourceNotFoundException {
    public MomentAuthorNotFoundException(Long studentId) {
        super("Student not found: " + studentId);
    }
}
