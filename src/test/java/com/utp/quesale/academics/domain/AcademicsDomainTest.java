package com.utp.quesale.academics.domain;

import com.utp.quesale.academics.domain.aggregates.CatalogEntry;
import com.utp.quesale.academics.domain.aggregates.ProfessorReview;
import com.utp.quesale.academics.domain.aggregates.StudyMaterial;
import com.utp.quesale.academics.domain.exceptions.AcademicNotAllowedException;
import com.utp.quesale.academics.domain.exceptions.UnsafeAcademicTextException;
import com.utp.quesale.academics.domain.valueobjects.ContentStatus;
import com.utp.quesale.academics.domain.valueobjects.MaterialKind;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class AcademicsDomainTest {
    private static final Instant NOW = Instant.parse("2026-12-02T12:00:00Z");
    private static final byte[] PDF = {'%', 'P', 'D', 'F', '-', '1', '.', '7'};

    @Test
    @DisplayName("Un curso o profesor guarda el nombre limpio y su forma normalizada sin tildes ni mayusculas")
    void catalogNormalizesNames() {
        CatalogEntry professor = CatalogEntry.create(9L, "  Ramón   Pérez  Díaz ", NOW);

        assertEquals("Ramón Pérez Díaz", professor.getName());
        assertEquals("ramon perez diaz", professor.getNormalizedName());
        assertThrows(IllegalArgumentException.class, () -> CatalogEntry.create(9L, "ab", NOW));
        assertThrows(UnsafeAcademicTextException.class, () -> CatalogEntry.create(9L, "Profe idiota", NOW));
    }

    @Test
    @DisplayName("El material se reconoce por sus bytes, limita tamaño y rechaza vender trabajos resueltos")
    void materialRules() {
        StudyMaterial material = StudyMaterial.share(9L, 3L, 4L, 1L, MaterialKind.NOTES, "Apuntes de Cálculo I", "Semana 1 a 5", PDF, NOW);

        assertEquals("application/pdf", material.getContentType());
        assertTrue(material.isActive());
        assertThrows(IllegalArgumentException.class, () -> StudyMaterial.share(9L, 3L, null, 1L, MaterialKind.NOTES, "Apuntes", "", new byte[]{1, 2, 3}, NOW));
        assertThrows(IllegalArgumentException.class, () -> StudyMaterial.share(9L, 3L, null, 1L, MaterialKind.NOTES, "Apuntes", "", new byte[StudyMaterial.MAX_BYTES + 1], NOW));
        assertThrows(UnsafeAcademicTextException.class, () -> StudyMaterial.share(9L, 3L, null, 1L, MaterialKind.PRACTICE, "Examen resuelto final", "", PDF, NOW));
        assertThrows(UnsafeAcademicTextException.class, () -> StudyMaterial.share(9L, 3L, null, 1L, MaterialKind.NOTES, "Apuntes", "Escribeme al 987654321", PDF, NOW));
    }

    @Test
    @DisplayName("Solo quien subio el material lo retira, y la moderacion oculta solo lo activo")
    void materialLifecycle() {
        StudyMaterial material = StudyMaterial.share(9L, 3L, null, 1L, MaterialKind.SUMMARY, "Resumen de Física", "", PDF, NOW);

        assertThrows(AcademicNotAllowedException.class, () -> material.remove(2L));
        material.remove(1L);
        assertEquals(ContentStatus.REMOVED, material.getStatus());
        material.hide();
        assertEquals(ContentStatus.REMOVED, material.getStatus());
    }

    @Test
    @DisplayName("La reseña exige calificación y dificultad de 1 a 5, texto de 10 a 500 y pasa el filtro")
    void reviewRules() {
        ProfessorReview review = ProfessorReview.write(4L, 3L, 1L, 5, 3, "Explica muy bien y responde dudas", NOW);

        assertEquals(5, review.getRating());
        assertTrue(review.isActive());
        assertThrows(IllegalArgumentException.class, () -> ProfessorReview.write(4L, null, 1L, 0, 3, "Explica muy bien", NOW));
        assertThrows(IllegalArgumentException.class, () -> ProfessorReview.write(4L, null, 1L, 4, 6, "Explica muy bien", NOW));
        assertThrows(IllegalArgumentException.class, () -> ProfessorReview.write(4L, null, 1L, 4, 3, "Corto", NOW));
        assertThrows(UnsafeAcademicTextException.class, () -> ProfessorReview.write(4L, null, 1L, 1, 5, "Es un imbecil total con todos", NOW));
        review.hide();
        assertFalse(review.isActive());
    }
}
