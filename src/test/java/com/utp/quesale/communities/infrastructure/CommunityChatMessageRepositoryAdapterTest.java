package com.utp.quesale.communities.infrastructure;

import com.utp.quesale.communities.domain.aggregates.Community;
import com.utp.quesale.communities.domain.aggregates.CommunityChatMessage;
import com.utp.quesale.communities.infrastructure.persistence.jpa.adapters.CommunityChatMessageRepositoryAdapter;
import com.utp.quesale.communities.infrastructure.persistence.jpa.adapters.CommunityRepositoryAdapter;
import com.utp.quesale.communities.infrastructure.persistence.jpa.mappers.CommunityChatMessagePersistenceMapper;
import com.utp.quesale.communities.infrastructure.persistence.jpa.mappers.CommunityPersistenceMapper;
import com.utp.quesale.iam.infrastructure.persistence.jpa.entities.UniversityJpaEntity;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import({CommunityChatMessageRepositoryAdapter.class, CommunityChatMessagePersistenceMapper.class,
        CommunityRepositoryAdapter.class, CommunityPersistenceMapper.class})
class CommunityChatMessageRepositoryAdapterTest {

    @Autowired
    private CommunityChatMessageRepositoryAdapter chatRepository;

    @Autowired
    private CommunityRepositoryAdapter communityRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    @DisplayName("Guarda un mensaje del chat con su comunidad y su autor")
    void savesMessage() {
        UniversityJpaEntity university = persistUniversity();
        StudentJpaEntity author = persistStudent(university, "mafer@utp.edu.pe", "20261001");
        Community community = communityRepository.save(
                new Community(university.getId(), "Club de ajedrez", null, author.getId()));

        CommunityChatMessage saved = chatRepository.save(community.sendChatMessage(author.getId(), "Hola"));
        entityManager.flush();
        entityManager.clear();

        List<CommunityChatMessage> found = chatRepository.findLatestByCommunityId(community.getId(), 100);
        assertEquals(1, found.size());
        assertEquals(saved.getId(), found.get(0).getId());
        assertEquals(author.getId(), found.get(0).getAuthorId());
        assertEquals("Hola", found.get(0).getContent());
    }

    @Test
    @DisplayName("Devuelve solo los últimos mensajes de esa comunidad, del más antiguo al más reciente")
    void returnsLatestOldestFirstOnlyForThatCommunity() {
        UniversityJpaEntity university = persistUniversity();
        StudentJpaEntity author = persistStudent(university, "mafer@utp.edu.pe", "20261001");
        Community chess = communityRepository.save(new Community(university.getId(), "Club de ajedrez", null, author.getId()));
        Community volley = communityRepository.save(new Community(university.getId(), "Vóley", null, author.getId()));
        Instant now = Instant.now();
        chatRepository.save(new CommunityChatMessage(null, chess.getId(), author.getId(), "Primero", now.minusSeconds(30)));
        chatRepository.save(new CommunityChatMessage(null, chess.getId(), author.getId(), "Segundo", now.minusSeconds(20)));
        chatRepository.save(new CommunityChatMessage(null, chess.getId(), author.getId(), "Tercero", now.minusSeconds(10)));
        chatRepository.save(new CommunityChatMessage(null, volley.getId(), author.getId(), "Otro chat", now));
        entityManager.flush();
        entityManager.clear();

        List<CommunityChatMessage> found = chatRepository.findLatestByCommunityId(chess.getId(), 2);
        assertEquals(List.of("Segundo", "Tercero"), found.stream().map(CommunityChatMessage::getContent).toList());
    }

    private UniversityJpaEntity persistUniversity() {
        UniversityJpaEntity university = new UniversityJpaEntity();
        university.setName("Universidad Tecnológica del Perú");
        university.setEmailDomain("utp.edu.pe");
        university.setActive(true);
        university.setCreatedAt(Instant.now());
        entityManager.persist(university);
        return university;
    }

    private StudentJpaEntity persistStudent(UniversityJpaEntity university, String email, String recordId) {
        StudentJpaEntity student = new StudentJpaEntity();
        student.setRecordId(recordId);
        student.setUniversity(university);
        student.setEmail(email);
        student.setFirstName("Estudiante");
        student.setLastName("Prueba");
        student.setCreatedAt(Instant.now());
        entityManager.persist(student);
        return student;
    }
}
