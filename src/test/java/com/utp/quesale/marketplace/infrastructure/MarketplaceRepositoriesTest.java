package com.utp.quesale.marketplace.infrastructure;

import com.utp.quesale.iam.infrastructure.persistence.jpa.entities.UniversityJpaEntity;
import com.utp.quesale.marketplace.domain.aggregates.Listing;
import com.utp.quesale.marketplace.domain.aggregates.ListingReport;
import com.utp.quesale.marketplace.domain.valueobjects.ListingCategory;
import com.utp.quesale.marketplace.domain.valueobjects.ListingStatus;
import com.utp.quesale.marketplace.domain.valueobjects.ReportReason;
import com.utp.quesale.marketplace.infrastructure.persistence.jpa.adapters.ListingReportRepositoryAdapter;
import com.utp.quesale.marketplace.infrastructure.persistence.jpa.adapters.ListingRepositoryAdapter;
import com.utp.quesale.marketplace.infrastructure.persistence.jpa.adapters.ListingPhotoRepositoryAdapter;
import com.utp.quesale.marketplace.domain.valueobjects.ListingPhoto;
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
@Import({ListingRepositoryAdapter.class, ListingReportRepositoryAdapter.class, ListingPhotoRepositoryAdapter.class})
class MarketplaceRepositoriesTest {
    private static final Instant NOW = Instant.parse("2026-12-01T12:00:00Z");

    @Autowired
    private ListingRepositoryAdapter listings;
    @Autowired
    private ListingReportRepositoryAdapter reports;
    @Autowired
    private ListingPhotoRepositoryAdapter photos;
    @Autowired
    private EntityManager entityManager;

    private UniversityJpaEntity university;
    private UniversityJpaEntity other;
    private Long seller;
    private Long buyer;

    @Test
    void savesReadsAndRemovesListingPhotos() {
        Listing listing = listings.save(Listing.publish(seller, university.getId(), ListingCategory.BOOK, "Libro", "", 1000, NOW));
        ListingPhoto photo = ListingPhoto.create(listing.getId(), new byte[]{(byte) 0xff, (byte) 0xd8, (byte) 0xff});
        photos.lockListing(listing.getId());
        photos.add(photo, 0);
        entityManager.flush();
        entityManager.clear();
        assertEquals(1, photos.countByListing(listing.getId()));
        assertEquals(List.of(photo.key()), photos.keysByListings(List.of(listing.getId())).get(listing.getId()));
        assertArrayEquals(photo.data(), photos.findByKey(photo.key()).orElseThrow().data());
        assertTrue(photos.delete(listing.getId(), photo.key()));
        assertFalse(photos.delete(listing.getId(), photo.key()));
    }

    @BeforeEach
    void setUp() {
        university = university("Mercado U", "mercado.edu");
        other = university("Otra U", "otra.edu");
        seller = student(university, "a@mercado.edu", "20261201");
        buyer = student(university, "b@mercado.edu", "20261202");
    }

    @Test
    @DisplayName("Guarda una publicación y la vuelve a leer completa")
    void savesAndReloads() {
        Listing saved = listings.save(Listing.publish(seller, university.getId(), ListingCategory.CALCULATOR,
                "Casio fx-991", "Con tapa", 4500, NOW));
        entityManager.flush();
        entityManager.clear();

        Listing read = listings.findById(saved.getId()).orElseThrow();

        assertEquals(seller, read.getSellerId());
        assertEquals(university.getId(), read.getUniversityId());
        assertEquals(ListingCategory.CALCULATOR, read.getCategory());
        assertEquals(4500, read.getPriceCents());
        assertEquals(ListingStatus.ACTIVE, read.getStatus());
    }

    @Test
    @DisplayName("Lista solo lo activo de la universidad, filtra por categoría y ordena del más nuevo al más viejo")
    void listsActiveByUniversity() {
        Listing old = listings.save(Listing.publish(seller, university.getId(), ListingCategory.BOOK, "Libro viejo", "", 1000, NOW));
        Listing recent = listings.save(Listing.publish(buyer, university.getId(), ListingCategory.ROOM, "Cuarto cerca", "", 80000, NOW.plusSeconds(60)));
        Listing sold = listings.save(Listing.publish(seller, university.getId(), ListingCategory.BOOK, "Libro vendido", "", 1000, NOW));
        sold.markSold(seller, NOW);
        listings.save(sold);
        Long outsider = student(other, "c@otra.edu", "20261203");
        listings.save(Listing.publish(outsider, other.getId(), ListingCategory.BOOK, "Libro de otra", "", 1000, NOW));
        entityManager.flush();
        entityManager.clear();

        List<Listing> all = listings.findActive(university.getId(), null, 10);
        List<Listing> books = listings.findActive(university.getId(), ListingCategory.BOOK, 10);

        assertEquals(List.of(recent.getId(), old.getId()), all.stream().map(Listing::getId).toList());
        assertEquals(List.of(old.getId()), books.stream().map(Listing::getId).toList());
        assertEquals(1, listings.findActive(university.getId(), null, 1).size());
    }

    @Test
    @DisplayName("Cuenta las activas del vendedor y lista todas las suyas, también las vendidas")
    void countsAndListsBySeller() {
        listings.save(Listing.publish(seller, university.getId(), ListingCategory.BOOK, "Uno", "", 1000, NOW));
        Listing sold = listings.save(Listing.publish(seller, university.getId(), ListingCategory.BOOK, "Dos", "", 1000, NOW));
        sold.markSold(seller, NOW);
        listings.save(sold);
        entityManager.flush();
        entityManager.clear();

        assertEquals(1, listings.countActiveBySeller(seller));
        assertEquals(2, listings.findBySeller(seller, 10).size());
        assertEquals(0, listings.findBySeller(buyer, 10).size());
    }

    @Test
    @DisplayName("Guarda reportes, detecta al que ya reportó y cuenta los reportes de la publicación")
    void savesReports() {
        Listing listing = listings.save(Listing.publish(seller, university.getId(), ListingCategory.BOOK, "Libro", "", 1000, NOW));
        reports.save(new ListingReport(null, listing.getId(), buyer, ReportReason.SCAM, "Pide adelanto", NOW));
        entityManager.flush();
        entityManager.clear();

        assertTrue(reports.exists(listing.getId(), buyer));
        assertFalse(reports.exists(listing.getId(), seller));
        assertEquals(1, reports.countByListing(listing.getId()));
    }

    private UniversityJpaEntity university(String name, String domain) {
        UniversityJpaEntity entity = new UniversityJpaEntity();
        entity.setName(name);
        entity.setEmailDomain(domain);
        entity.setActive(true);
        entity.setCreatedAt(NOW);
        entityManager.persist(entity);
        return entity;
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
