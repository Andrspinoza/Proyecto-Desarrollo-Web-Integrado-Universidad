package com.utp.quesale.messaging.interfaces.acl;

import java.util.Optional;
import java.util.Set;

public interface MessagingContextFacade {
    Optional<Set<Long>> participantsOf(Long messageId);
}
