package com.utp.quesale.profiles.infrastructure.persistence.jpa.purge;

import com.utp.quesale.iam.domain.events.StudentAccountDeletedEvent;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import jakarta.persistence.EntityManager;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
public class ProfilesAccountPurger {
    static final String DELETED_FIRST_NAME = "Usuario";
    static final String DELETED_LAST_NAME = "eliminado";

    private final EntityManager entityManager;

    public ProfilesAccountPurger(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @EventListener
    @Order(90)
    public void on(StudentAccountDeletedEvent event) {
        Long id = event.studentId();
        entityManager.createQuery("delete from ProfileVisitJpaEntity v where v.viewer.id = :id or v.viewed.id = :id")
                .setParameter("id", id).executeUpdate();
        entityManager.createQuery("delete from StudentPhotoJpaEntity p where p.studentId = :id")
                .setParameter("id", id).executeUpdate();
        entityManager.createQuery("delete from StudentGalleryPhotoJpaEntity g where g.student.id = :id")
                .setParameter("id", id).executeUpdate();
        StudentJpaEntity student = entityManager.find(StudentJpaEntity.class, id);
        if (student == null) return;
        student.setProfile(null);
        student.setEmail(deletedEmail(id));
        student.setFirstName(DELETED_FIRST_NAME);
        student.setLastName(DELETED_LAST_NAME);
        entityManager.flush();
    }

    static String deletedEmail(Long id) {
        return "eliminado-" + id + "@cuenta-eliminada.invalid";
    }
}
