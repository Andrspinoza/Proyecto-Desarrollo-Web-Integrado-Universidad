package com.utp.quesale.academics.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.ResourceNotFoundException;

public class AcademicNotFoundException extends ResourceNotFoundException {
    public AcademicNotFoundException(String message) {
        super(message);
    }
}
