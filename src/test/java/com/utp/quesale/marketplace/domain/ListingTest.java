package com.utp.quesale.marketplace.domain;

import com.utp.quesale.marketplace.domain.aggregates.Listing;
import com.utp.quesale.marketplace.domain.aggregates.ListingReport;
import com.utp.quesale.marketplace.domain.exceptions.ListingNotYoursException;
import com.utp.quesale.marketplace.domain.exceptions.ProhibitedListingException;
import com.utp.quesale.marketplace.domain.services.ProhibitedContentPolicy;
import com.utp.quesale.marketplace.domain.valueobjects.ListingCategory;
import com.utp.quesale.marketplace.domain.valueobjects.ListingStatus;
import com.utp.quesale.marketplace.domain.valueobjects.ReportReason;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class ListingTest {
    private static final Instant NOW = Instant.parse("2026-12-01T12:00:00Z");

    private static Listing book() {
        return new Listing(5L, 1L, 9L, ListingCategory.BOOK, "  Cálculo de Stewart  ", "Séptima edición, casi nuevo", 6000,
                ListingStatus.ACTIVE, NOW, NOW);
    }

    @Test
    @DisplayName("Publica activa, con el título limpio y la universidad del vendedor")
    void publishesActive() {
        Listing listing = Listing.publish(1L, 9L, ListingCategory.BOOK, "  Cálculo de Stewart  ", "Séptima edición", 6000, NOW);

        assertEquals(ListingStatus.ACTIVE, listing.getStatus());
        assertEquals("Cálculo de Stewart", listing.getTitle());
        assertEquals(9L, listing.getUniversityId());
        assertTrue(listing.isOpen());
    }

    @Test
    @DisplayName("Toma los hashtags del título y la descripción, sin tildes ni repetidos y con un máximo")
    void readsHashtags() {
        Listing listing = Listing.publish(1L, 9L, ListingCategory.BOOK, "Libro #Cálculo #ingeniería", "Como nuevo #calculo #UTP #a", 6000, NOW);

        assertEquals(java.util.List.of("calculo", "ingenieria", "utp"), listing.hashtags());
        assertEquals(Listing.MAX_HASHTAGS, Listing.publish(1L, 9L, ListingCategory.CLASS, "Varios",
                "#uno #dos #tres #cuatro #cinco #seis #siete #ocho #nueve", 0, NOW).hashtags().size());
    }

    @Test
    @DisplayName("Rechaza título corto o largo, descripción enorme, precio fuera de rango y datos vacíos")
    void rejectsInvalidData() {
        assertThrows(IllegalArgumentException.class, () -> Listing.publish(1L, 9L, ListingCategory.BOOK, "ab", "", 0, NOW));
        assertThrows(IllegalArgumentException.class, () -> Listing.publish(1L, 9L, ListingCategory.BOOK, "a".repeat(81), "", 0, NOW));
        assertThrows(IllegalArgumentException.class, () -> Listing.publish(1L, 9L, ListingCategory.BOOK, "Libro", "x".repeat(1001), 0, NOW));
        assertThrows(IllegalArgumentException.class, () -> Listing.publish(1L, 9L, ListingCategory.BOOK, "Libro", "", -1, NOW));
        assertThrows(IllegalArgumentException.class, () -> Listing.publish(1L, 9L, ListingCategory.BOOK, "Libro", "", Listing.MAX_PRICE_CENTS + 1, NOW));
        assertThrows(IllegalArgumentException.class, () -> Listing.publish(1L, 9L, null, "Libro", "", 0, NOW));
        assertThrows(IllegalArgumentException.class, () -> Listing.publish(0L, 9L, ListingCategory.BOOK, "Libro", "", 0, NOW));
    }

    @Test
    @DisplayName("El filtro rechaza contenido prohibido sin importar tildes ni mayúsculas")
    void filtersProhibitedContent() {
        assertThrows(ProhibitedListingException.class, () -> Listing.publish(1L, 9L, ListingCategory.CLASS, "Hago tu TESIS rápido", "", 0, NOW));
        assertThrows(ProhibitedListingException.class, () -> Listing.publish(1L, 9L, ListingCategory.BOOK, "Libro", "Vendo droga barata", 0, NOW));
        assertThrows(ProhibitedListingException.class, () -> Listing.publish(1L, 9L, ListingCategory.BOOK, "Exámenes resueltos", "", 0, NOW));
    }

    @Test
    @DisplayName("No bloquea palabras que solo contienen un término prohibido")
    void allowsHarmlessLookalikes() {
        assertFalse(ProhibitedContentPolicy.isProhibited("Armario de madera", "cuarto para estudiantes"));
        assertFalse(ProhibitedContentPolicy.isProhibited("Calculadora científica", null));
        assertTrue(ProhibitedContentPolicy.isProhibited("Pistola de agua", ""));
    }

    @Test
    @DisplayName("Solo el vendedor la marca vendida o la retira, y una vendida ya no cambia")
    void sellerManagesTheListing() {
        Listing listing = book();

        assertThrows(ListingNotYoursException.class, () -> listing.markSold(2L, NOW));
        listing.markSold(1L, NOW.plusSeconds(60));
        assertEquals(ListingStatus.SOLD, listing.getStatus());
        assertFalse(listing.isOpen());
        assertThrows(IllegalStateException.class, () -> listing.markSold(1L, NOW));
        listing.remove(1L, NOW);
        assertEquals(ListingStatus.REMOVED, listing.getStatus());
        assertThrows(IllegalStateException.class, () -> listing.remove(1L, NOW));
    }

    @Test
    @DisplayName("La moderación oculta solo lo activo")
    void hidesOnlyActiveListings() {
        Listing active = book();
        active.hide(NOW);
        assertEquals(ListingStatus.HIDDEN, active.getStatus());

        Listing sold = book();
        sold.markSold(1L, NOW);
        sold.hide(NOW);
        assertEquals(ListingStatus.SOLD, sold.getStatus());
    }

    @Test
    @DisplayName("Un reporte exige motivo y limita el detalle")
    void reportValidation() {
        assertEquals("Parece estafa", new ListingReport(null, 5L, 2L, ReportReason.SCAM, " Parece estafa ", NOW).getDetails());
        assertNull(new ListingReport(null, 5L, 2L, ReportReason.SPAM, "  ", NOW).getDetails());
        assertThrows(IllegalArgumentException.class, () -> new ListingReport(null, 5L, 2L, null, null, NOW));
        assertThrows(IllegalArgumentException.class, () -> new ListingReport(null, 5L, 2L, ReportReason.OTHER, "x".repeat(501), NOW));
    }
}
