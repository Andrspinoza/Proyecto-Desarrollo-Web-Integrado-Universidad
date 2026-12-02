package com.utp.quesale.chatextras.infrastructure;

import com.utp.quesale.chatextras.domain.aggregates.ChatMedia;
import com.utp.quesale.chatextras.domain.aggregates.ChatReaction;
import com.utp.quesale.chatextras.domain.valueobjects.MediaKind;
import com.utp.quesale.chatextras.domain.valueobjects.ReactionTarget;
import com.utp.quesale.chatextras.infrastructure.persistence.jpa.adapters.ChatMediaRepositoryAdapter;
import com.utp.quesale.chatextras.infrastructure.persistence.jpa.adapters.ReactionRepositoryAdapter;
import com.utp.quesale.iam.infrastructure.persistence.jpa.entities.UniversityJpaEntity;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import({ChatMediaRepositoryAdapter.class, ReactionRepositoryAdapter.class})
class ChatExtrasRepositoriesTest {
    private static final Instant NOW = Instant.parse("2026-12-01T12:00:00Z");
    private static final byte[] PNG = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 1, 2, 3};
    private static final byte[] WEBM = {0x1A, 0x45, (byte) 0xDF, (byte) 0xA3, 1, 2, 3, 4};

    @Autowired
    private ChatMediaRepositoryAdapter media;
    @Autowired
    private ReactionRepositoryAdapter reactions;
    @Autowired
    private EntityManager entityManager;

    private Long one;
    private Long two;
    private Long three;

    @BeforeEach
    void setUp() {
        UniversityJpaEntity university = new UniversityJpaEntity();
        university.setName("Chat U");
        university.setEmailDomain("chat.edu");
        university.setActive(true);
        university.setCreatedAt(NOW);
        entityManager.persist(university);
        one = student(university, "a@chat.edu", "20261201");
        two = student(university, "b@chat.edu", "20261202");
        three = student(university, "c@chat.edu", "20261203");
    }

    @Test
    @DisplayName("Guarda sticker, voz y foto, y la lista entre dos no trae los bytes")
    void savesAndListsWithoutBytes() {
        media.save(ChatMedia.sticker(one, two, "fire", NOW));
        ChatMedia voice = media.save(ChatMedia.voice(two, one, WEBM, NOW.plusSeconds(1)));
        media.save(ChatMedia.photoOnce(one, two, PNG, NOW.plusSeconds(2)));
        media.save(ChatMedia.sticker(one, three, "wave", NOW));
        entityManager.flush();
        entityManager.clear();

        List<ChatMedia> list = media.findBetween(two, one, 10);

        assertEquals(3, list.size());
        assertEquals(MediaKind.PHOTO_ONCE, list.get(0).getKind());
        assertTrue(list.stream().allMatch(item -> item.getData() == null));
        assertArrayEquals(WEBM, media.findById(voice.getId()).orElseThrow().getData());
        assertEquals(1, media.findBetween(one, two, 1).size());
    }

    @Test
    @DisplayName("Al abrir la foto de una vista se borran los bytes y queda la fecha en la base")
    void viewOnceErasesTheBytes() {
        ChatMedia saved = media.save(ChatMedia.photoOnce(one, two, PNG, NOW));
        entityManager.flush();
        entityManager.clear();

        ChatMedia locked = media.findByIdForUpdate(saved.getId()).orElseThrow();
        assertArrayEquals(PNG, locked.viewOnce(two, NOW.plusSeconds(10)));
        media.save(locked);
        entityManager.flush();
        entityManager.clear();

        ChatMedia after = media.findById(saved.getId()).orElseThrow();
        assertNull(after.getData());
        assertEquals(NOW.plusSeconds(10), after.getSeenAt());
    }

    @Test
    @DisplayName("Guarda una reaccion, la cambia sin duplicar y la quita")
    void reactions() {
        ChatReaction first = reactions.save(new ChatReaction(null, ReactionTarget.MESSAGE, 50L, one, "like", NOW));
        ChatReaction changed = reactions.save(reactions.find(ReactionTarget.MESSAGE, 50L, one).orElseThrow().changedTo("fire", NOW.plusSeconds(1)));
        reactions.save(new ChatReaction(null, ReactionTarget.MESSAGE, 50L, two, "love", NOW));
        reactions.save(new ChatReaction(null, ReactionTarget.MEDIA, 50L, two, "wow", NOW));
        entityManager.flush();
        entityManager.clear();

        assertEquals(first.getId(), changed.getId());
        List<ChatReaction> onMessage = reactions.findByTargets(ReactionTarget.MESSAGE, List.of(50L, 51L));
        assertEquals(2, onMessage.size());
        assertEquals("fire", reactions.find(ReactionTarget.MESSAGE, 50L, one).orElseThrow().getEmoji());
        reactions.delete(first.getId());
        entityManager.flush();
        assertTrue(reactions.find(ReactionTarget.MESSAGE, 50L, one).isEmpty());
        assertTrue(reactions.findByTargets(ReactionTarget.MEDIA, List.of()).isEmpty());
    }

    private Long student(UniversityJpaEntity university, String email, String recordId) {
        StudentJpaEntity student = new StudentJpaEntity();
        student.setRecordId(recordId);
        student.setUniversity(university);
        student.setEmail(email);
        student.setFirstName("Estudiante");
        student.setLastName("Prueba");
        student.setCreatedAt(NOW);
        entityManager.persist(student);
        return student.getId();
    }
}
