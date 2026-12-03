package com.utp.quesale.academics.application;

import com.utp.quesale.academics.application.dtos.AcademicDtos.CatalogDto;
import com.utp.quesale.academics.application.dtos.AcademicDtos.ProfessorDetailDto;
import com.utp.quesale.academics.application.handlers.AcademicCommandHandler;
import com.utp.quesale.academics.application.handlers.AcademicQueryHandler;
import com.utp.quesale.academics.application.services.AcademicAccess;
import com.utp.quesale.academics.domain.aggregates.AcademicReport;
import com.utp.quesale.academics.domain.aggregates.CatalogEntry;
import com.utp.quesale.academics.domain.aggregates.ProfessorReview;
import com.utp.quesale.academics.domain.aggregates.StudyMaterial;
import com.utp.quesale.academics.domain.exceptions.AcademicNotAllowedException;
import com.utp.quesale.academics.domain.exceptions.AcademicNotFoundException;
import com.utp.quesale.academics.domain.exceptions.DuplicateAcademicException;
import com.utp.quesale.academics.domain.repositories.AcademicRepositories.*;
import com.utp.quesale.academics.domain.valueobjects.ContentStatus;
import com.utp.quesale.academics.domain.valueobjects.MaterialKind;
import com.utp.quesale.academics.domain.valueobjects.ReportReason;
import com.utp.quesale.academics.domain.valueobjects.ReportTarget;
import com.utp.quesale.moderation.interfaces.acl.ModerationContextFacade;
import com.utp.quesale.profiles.interfaces.acl.ProfilesContextFacade;
import com.utp.quesale.shared.domain.features.Feature;
import com.utp.quesale.shared.domain.features.FeatureDisabledException;
import com.utp.quesale.shared.domain.features.FeatureFlags;
import com.utp.quesale.academics.application.dtos.AcademicDtos;
import com.utp.quesale.academics.domain.services.ProfessorRanking;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AcademicHandlersTest {
    private static final Instant NOW = Instant.parse("2026-12-02T12:00:00Z");
    private static final byte[] PDF = {'%', 'P', 'D', 'F', '-', '1'};

    private final ProfilesContextFacade profiles = mock(ProfilesContextFacade.class);
    private final ModerationContextFacade moderation = mock(ModerationContextFacade.class);
    private final Map<Long, CatalogEntry> courseStore = new LinkedHashMap<>();
    private final Map<Long, CatalogEntry> professorStore = new LinkedHashMap<>();
    private final Map<Long, StudyMaterial> materialStore = new LinkedHashMap<>();
    private final Map<Long, ProfessorReview> reviewStore = new LinkedHashMap<>();
    private final List<AcademicReport> reportStore = new ArrayList<>();
    private boolean enabled = true;
    private long sequence = 0;

    private AcademicCommandHandler commands;
    private AcademicQueryHandler queries;

    private CatalogEntry copy(CatalogEntry c) {
        return c.getId() != null ? c : new CatalogEntry(++sequence, c.getUniversityId(), c.getName(), c.getCreatedAt());
    }

    @BeforeEach
    void setUp() {
        when(profiles.universityOfStudent(anyLong())).thenReturn(Optional.of(9L));
        FeatureFlags features = new FeatureFlags() {
            public boolean isEnabled(Feature feature) { return enabled; }
            public Map<String, Boolean> snapshot() { return Map.of(); }
        };
        CourseRepository courses = new CourseRepository() {
            public CatalogEntry save(CatalogEntry c) { CatalogEntry s = copy(c); courseStore.put(s.getId(), s); return s; }
            public Optional<CatalogEntry> findById(Long id) { return Optional.ofNullable(courseStore.get(id)); }
            public Optional<CatalogEntry> findByName(Long u, String n) {
                return courseStore.values().stream().filter(c -> c.getUniversityId().equals(u) && c.getNormalizedName().equals(n)).findFirst();
            }
            public List<CatalogEntry> search(Long u, String t, int l) {
                return courseStore.values().stream().filter(c -> c.getUniversityId().equals(u) && c.getNormalizedName().contains(t)).toList();
            }
        };
        ProfessorRepository professors = new ProfessorRepository() {
            public CatalogEntry save(CatalogEntry c) { CatalogEntry s = copy(c); professorStore.put(s.getId(), s); return s; }
            public Optional<CatalogEntry> findById(Long id) { return Optional.ofNullable(professorStore.get(id)); }
            public Optional<CatalogEntry> findByName(Long u, String n) {
                return professorStore.values().stream().filter(c -> c.getUniversityId().equals(u) && c.getNormalizedName().equals(n)).findFirst();
            }
            public List<CatalogEntry> search(Long u, String t, int l) {
                return professorStore.values().stream().filter(c -> c.getUniversityId().equals(u) && c.getNormalizedName().contains(t)).toList();
            }
        };
        MaterialRepository materials = new MaterialRepository() {
            public StudyMaterial save(StudyMaterial m, byte[] file) {
                StudyMaterial s = new StudyMaterial(++sequence, m.getUniversityId(), m.getCourseId(), m.getProfessorId(), m.getUploaderId(),
                        m.getKind(), m.getTitle(), m.getDescription(), m.getContentType(), m.getStatus(), m.getCreatedAt());
                materialStore.put(s.getId(), s);
                return s;
            }
            public StudyMaterial update(StudyMaterial m) { materialStore.put(m.getId(), m); return m; }
            public Optional<StudyMaterial> findById(Long id) { return Optional.ofNullable(materialStore.get(id)); }
            public Optional<byte[]> fileOf(Long id) { return materialStore.containsKey(id) ? Optional.of(PDF) : Optional.empty(); }
            public List<StudyMaterial> findActive(Long u, Long c, Long p, int l) {
                return materialStore.values().stream().filter(m -> m.isActive() && m.getUniversityId().equals(u)
                        && (c == null || m.getCourseId().equals(c)) && (p == null || p.equals(m.getProfessorId()))).toList();
            }
        };
        ReviewRepository reviews = new ReviewRepository() {
            public ProfessorReview save(ProfessorReview r) {
                ProfessorReview s = r.getId() != null ? r : new ProfessorReview(++sequence, r.getProfessorId(), r.getCourseId(),
                        r.getAuthorId(), r.getRating(), r.getDifficulty(), r.getText(), r.getStatus(), r.getCreatedAt());
                reviewStore.put(s.getId(), s);
                return s;
            }
            public Optional<ProfessorReview> findById(Long id) { return Optional.ofNullable(reviewStore.get(id)); }
            public boolean existsByAuthor(Long p, Long a) {
                return reviewStore.values().stream().anyMatch(r -> r.getProfessorId().equals(p) && r.getAuthorId().equals(a));
            }
            public List<ProfessorReview> findActiveByProfessor(Long p, int l) {
                return reviewStore.values().stream().filter(r -> r.isActive() && r.getProfessorId().equals(p)).toList();
            }
            public List<ProfessorReview> findActiveByUniversity(Long u, int l) {
                return reviewStore.values().stream().filter(ProfessorReview::isActive).toList();
            }
        };
        ReportRepository reports = new ReportRepository() {
            public AcademicReport save(AcademicReport r) { reportStore.add(r); return r; }
            public boolean exists(ReportTarget t, Long id, Long reporter) {
                return reportStore.stream().anyMatch(r -> r.target() == t && r.targetId().equals(id) && r.reporterId().equals(reporter));
            }
            public long count(ReportTarget t, Long id) {
                return reportStore.stream().filter(r -> r.target() == t && r.targetId().equals(id)).count();
            }
        };
        AcademicAccess access = new AcademicAccess(courses, professors, profiles, moderation, features);
        commands = new AcademicCommandHandler(courses, professors, materials, reviews, reports, access, Clock.fixed(NOW, ZoneOffset.UTC));
        queries = new AcademicQueryHandler(courses, professors, materials, reviews, access);
    }

    @Test
    @DisplayName("Con la funcion apagada nada esta disponible")
    void offWhenDisabled() {
        enabled = false;

        assertThrows(FeatureDisabledException.class, () -> commands.addCourse(1L, "Calculo I"));
        assertThrows(FeatureDisabledException.class, () -> queries.courses(1L, ""));
    }

    @Test
    @DisplayName("Agregar un curso o profesor que ya existe devuelve el mismo, aunque cambien tildes o mayusculas")
    void catalogDeduplicates() {
        CatalogDto first = commands.addCourse(1L, "Cálculo I");
        CatalogDto again = commands.addCourse(2L, "  calculo   i ");
        CatalogDto professor = commands.addProfessor(1L, "Ramón Pérez");

        assertEquals(first.id(), again.id());
        assertEquals(1, queries.courses(3L, "calc").size());
        assertEquals(professor.id(), commands.addProfessor(2L, "RAMON PEREZ").id());
        assertEquals("Ramón Pérez", queries.professors(3L, "ramon").get(0).name());
    }

    @Test
    @DisplayName("El material exige un curso de la misma universidad y no muestra quien lo subio")
    void materialRules() {
        Long course = commands.addCourse(1L, "Cálculo I").id();
        Long professor = commands.addProfessor(1L, "Ramón Pérez").id();
        when(profiles.universityOfStudent(5L)).thenReturn(Optional.of(77L));

        Long id = commands.shareMaterial(1L, course, professor, MaterialKind.NOTES, "Apuntes de límites", "", PDF);

        assertThrows(AcademicNotFoundException.class, () -> commands.shareMaterial(5L, course, null, MaterialKind.NOTES, "Apuntes", "", PDF));
        var list = queries.materials(2L, course, null);
        assertEquals(1, list.size());
        assertEquals("Ramón Pérez", list.get(0).professorName());
        assertFalse(list.get(0).mine());
        assertTrue(queries.materials(1L, null, null).get(0).mine());
        assertArrayEquals(PDF, queries.file(2L, id).data());
        assertThrows(AcademicNotFoundException.class, () -> queries.file(5L, id));
        assertThrows(AcademicNotAllowedException.class, () -> commands.removeMaterial(2L, id));
        commands.removeMaterial(1L, id);
        assertTrue(queries.materials(2L, null, null).isEmpty());
    }

    @Test
    @DisplayName("Una reseña por persona; el detalle muestra al profesor con su nombre, promedios y sin autores")
    void reviewsAndAverages() {
        Long professor = commands.addProfessor(1L, "Ramón Pérez").id();
        commands.reviewProfessor(1L, professor, null, 5, 2, "Explica muy bien la teoria");
        commands.reviewProfessor(2L, professor, null, 3, 4, "Exige bastante en los examenes");

        assertThrows(DuplicateAcademicException.class, () -> commands.reviewProfessor(1L, professor, null, 1, 1, "Cambie de opinion ya"));
        ProfessorDetailDto detail = queries.professor(3L, professor);

        assertEquals("Ramón Pérez", detail.name());
        assertEquals(4.0, detail.averageRating());
        assertEquals(3.0, detail.averageDifficulty());
        assertEquals(2, detail.reviewCount());
        assertTrue(detail.reviews().stream().noneMatch(r -> r.mine()));
        when(moderation.isBlocked(3L, 2L)).thenReturn(true);
        assertEquals(1, queries.professor(3L, professor).reviewCount());
    }

    @Test
    @DisplayName("El ranking ordena por estrellas con ajuste para pocas reseñas, por menor dificultad y por curso")
    void ranksProfessors() {
        Long course = commands.addCourse(1L, "Cálculo I").id();
        Long ramon = commands.addProfessor(1L, "Ramón Pérez").id();
        Long lucia = commands.addProfessor(1L, "Lucía Torres").id();
        Long solo = commands.addProfessor(1L, "Uno Solo").id();
        commands.reviewProfessor(1L, ramon, course, 5, 4, "Explica muy bien la teoria");
        commands.reviewProfessor(2L, ramon, course, 4, 4, "Exige pero se aprende mucho");
        commands.reviewProfessor(3L, ramon, null, 5, 5, "El mejor del ciclo sin duda");
        commands.reviewProfessor(1L, lucia, null, 3, 1, "Facil pero no explica mucho");
        commands.reviewProfessor(1L, solo, null, 5, 3, "Una sola resena excelente");

        List<AcademicDtos.ProfessorRankingDto> best = queries.ranking(4L, null, ProfessorRanking.Order.BEST);
        assertEquals(List.of(ramon, solo, lucia), best.stream().map(AcademicDtos.ProfessorRankingDto::id).toList());
        assertTrue(best.get(0).recommended());
        assertFalse(best.get(1).recommended());
        assertEquals("Ramón Pérez", best.get(0).name());
        assertEquals(lucia, queries.ranking(4L, null, ProfessorRanking.Order.EASIEST).get(0).id());
        assertEquals(2, queries.ranking(4L, course, null).get(0).reviewCount());
    }

    @Test
    @DisplayName("Dos reportes ocultan una reseña y tres un material; no se reporta lo propio ni dos veces")
    void reportsHide() {
        Long course = commands.addCourse(1L, "Cálculo I").id();
        Long professor = commands.addProfessor(1L, "Ramón Pérez").id();
        Long review = commands.reviewProfessor(1L, professor, course, 1, 5, "Llega tarde a todas las clases");
        Long material = commands.shareMaterial(1L, course, null, MaterialKind.SUMMARY, "Resumen", "", PDF);

        assertThrows(IllegalArgumentException.class, () -> commands.report(1L, ReportTarget.REVIEW, review, ReportReason.OFFENSIVE));
        commands.report(2L, ReportTarget.REVIEW, review, ReportReason.OFFENSIVE);
        assertThrows(DuplicateAcademicException.class, () -> commands.report(2L, ReportTarget.REVIEW, review, ReportReason.SPAM));
        commands.report(3L, ReportTarget.REVIEW, review, ReportReason.WRONG_INFO);
        assertEquals(ContentStatus.HIDDEN, reviewStore.get(review).getStatus());

        commands.report(2L, ReportTarget.MATERIAL, material, ReportReason.CHEATING);
        commands.report(3L, ReportTarget.MATERIAL, material, ReportReason.CHEATING);
        assertTrue(materialStore.get(material).isActive());
        commands.report(4L, ReportTarget.MATERIAL, material, ReportReason.CHEATING);
        assertEquals(ContentStatus.HIDDEN, materialStore.get(material).getStatus());
    }
}
