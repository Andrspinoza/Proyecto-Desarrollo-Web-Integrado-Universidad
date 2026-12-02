package com.utp.quesale.moments.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.ForbiddenOperationException;

public class MomentNotYoursException extends ForbiddenOperationException {
    public MomentNotYoursException(Long momentId) {
        super("Only the author can do this with moment " + momentId);
    }
}
