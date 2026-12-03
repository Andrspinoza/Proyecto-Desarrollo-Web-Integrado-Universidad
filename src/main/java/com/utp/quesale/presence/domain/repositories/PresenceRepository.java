package com.utp.quesale.presence.domain.repositories;

import com.utp.quesale.presence.domain.model.StudentPresence;
import java.time.Instant;
import java.util.Collection;
import java.util.List;

public interface PresenceRepository {
    void ping(Long studentId, Instant now);
    List<StudentPresence> findByStudentIds(Collection<Long> studentIds);
}
