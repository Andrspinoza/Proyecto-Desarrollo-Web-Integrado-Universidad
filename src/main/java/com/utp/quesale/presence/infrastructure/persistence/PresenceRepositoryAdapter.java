package com.utp.quesale.presence.infrastructure.persistence;

import com.utp.quesale.presence.domain.model.StudentPresence;
import com.utp.quesale.presence.domain.repositories.PresenceRepository;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.Collection;
import java.util.List;

@Repository
public class PresenceRepositoryAdapter implements PresenceRepository {
    private final EntityManager entityManager;
    public PresenceRepositoryAdapter(EntityManager entityManager) { this.entityManager = entityManager; }

    @Override
    @Transactional
    public void ping(Long studentId, Instant now) {
        StudentJpaEntity student = entityManager.find(StudentJpaEntity.class, studentId, LockModeType.PESSIMISTIC_WRITE);
        if (student == null) throw new IllegalArgumentException("Student not found");
        StudentPresenceEntity presence = entityManager.find(StudentPresenceEntity.class, studentId);
        if (presence == null) entityManager.persist(new StudentPresenceEntity(student, now));
        else if (!presence.getLastSeenAt().isAfter(now.minusSeconds(60))) presence.setLastSeenAt(now);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentPresence> findByStudentIds(Collection<Long> ids) {
        if (ids.isEmpty()) return List.of();
        return entityManager.createQuery("select p from StudentPresenceEntity p where p.studentId in :ids", StudentPresenceEntity.class)
                .setParameter("ids", ids).getResultStream().map(p -> new StudentPresence(p.getStudentId(), p.getLastSeenAt())).toList();
    }
}
