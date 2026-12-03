package com.utp.quesale.marketplace.application;

import com.utp.quesale.marketplace.application.commands.ManageListingCommand;
import com.utp.quesale.marketplace.application.commands.PublishListingCommand;
import com.utp.quesale.marketplace.application.commands.ReportListingCommand;
import com.utp.quesale.marketplace.application.dtos.ListingDto;
import com.utp.quesale.marketplace.application.handlers.commands.ListingCommandHandler;
import com.utp.quesale.marketplace.application.handlers.queries.ListingQueryHandler;
import com.utp.quesale.marketplace.application.queries.GetListingQuery;
import com.utp.quesale.marketplace.application.queries.MyListingsQuery;
import com.utp.quesale.marketplace.application.queries.SearchListingsQuery;
import com.utp.quesale.marketplace.application.services.ListingAccess;
import com.utp.quesale.marketplace.domain.aggregates.Listing;
import com.utp.quesale.marketplace.domain.aggregates.ListingReport;
import com.utp.quesale.marketplace.domain.exceptions.AlreadyReportedException;
import com.utp.quesale.marketplace.domain.exceptions.ListingNotFoundException;
import com.utp.quesale.marketplace.domain.exceptions.ListingNotYoursException;
import com.utp.quesale.marketplace.domain.exceptions.ProhibitedListingException;
import com.utp.quesale.marketplace.domain.exceptions.TooManyListingsException;
import com.utp.quesale.marketplace.domain.repositories.ListingReportRepository;
import com.utp.quesale.marketplace.domain.repositories.ListingRepository;
import com.utp.quesale.marketplace.domain.valueobjects.ListingCategory;
import com.utp.quesale.marketplace.domain.valueobjects.ListingStatus;
import com.utp.quesale.marketplace.domain.valueobjects.ReportReason;
import com.utp.quesale.moderation.interfaces.acl.ModerationContextFacade;
import com.utp.quesale.profiles.interfaces.acl.ProfilesContextFacade;
import com.utp.quesale.shared.domain.features.Feature;
import com.utp.quesale.shared.domain.features.FeatureDisabledException;
import com.utp.quesale.shared.domain.features.FeatureFlags;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MarketplaceHandlersTest {
    private static final Instant NOW = Instant.parse("2026-12-01T12:00:00Z");

    private final Map<Long, Listing> store = new LinkedHashMap<>();
    private final List<ListingReport> reportStore = new ArrayList<>();
    private final ModerationContextFacade moderation = mock(ModerationContextFacade.class);
    private final ProfilesContextFacade profiles = mock(ProfilesContextFacade.class);
    private boolean enabled = true;
    private long sequence = 0;

    private final FeatureFlags features = new FeatureFlags() {
        public boolean isEnabled(Feature feature) { return enabled; }
        public Map<String, Boolean> snapshot() { return Map.of(); }
    };
    private ListingCommandHandler commands;
    private ListingQueryHandler queries;

    @BeforeEach
    void setUp() {
        when(profiles.universityOfStudent(anyLong())).thenReturn(Optional.of(9L));
        when(profiles.firstNameOfStudent(anyLong())).thenAnswer(call -> Optional.of("Alumno" + call.getArgument(0)));
        ListingRepository listings = new ListingRepository() {
            public Listing save(Listing l) {
                Listing saved = l.getId() != null ? l : new Listing(++sequence, l.getSellerId(), l.getUniversityId(), l.getCategory(),
                        l.getTitle(), l.getDescription(), l.getPriceCents(), l.getStatus(), l.getCreatedAt(), l.getUpdatedAt());
                store.put(saved.getId(), saved);
                return saved;
            }
            public Optional<Listing> findById(Long id) { return Optional.ofNullable(store.get(id)); }
            public List<Listing> findActive(Long university, ListingCategory category, int limit) {
                return store.values().stream().filter(l -> l.isOpen() && l.getUniversityId().equals(university)
                        && (category == null || l.getCategory() == category)).limit(limit).toList();
            }
            public List<Listing> findBySeller(Long sellerId, int limit) {
                return store.values().stream().filter(l -> l.getSellerId().equals(sellerId)).limit(limit).toList();
            }
            public long countActiveBySeller(Long sellerId) {
                return store.values().stream().filter(l -> l.getSellerId().equals(sellerId) && l.isOpen()).count();
            }
        };
        ListingReportRepository reports = new ListingReportRepository() {
            public ListingReport save(ListingReport r) { reportStore.add(r); return r; }
            public boolean exists(Long listingId, Long reporterId) {
                return reportStore.stream().anyMatch(r -> r.getListingId().equals(listingId) && r.getReporterId().equals(reporterId));
            }
            public long countByListing(Long listingId) {
                return reportStore.stream().filter(r -> r.getListingId().equals(listingId)).count();
            }
        };
        ListingAccess access = new ListingAccess(listings, moderation, profiles, features,
                mock(com.utp.quesale.marketplace.domain.repositories.ListingPhotoRepository.class));
        commands = new ListingCommandHandler(listings, reports, profiles, access, features, Clock.fixed(NOW, ZoneOffset.UTC));
        queries = new ListingQueryHandler(listings, access, moderation, profiles, features);
    }

    private ListingDto publish(Long seller, ListingCategory category, String title) {
        return commands.publish(new PublishListingCommand(seller, category, title, "En buen estado", 5000));
    }

    @Test
    @DisplayName("Con la función apagada nada está disponible")
    void offWhenDisabled() {
        enabled = false;

        assertThrows(FeatureDisabledException.class, () -> publish(1L, ListingCategory.BOOK, "Libro"));
        assertThrows(FeatureDisabledException.class, () -> queries.handle(new SearchListingsQuery(1L, null, null)));
        assertThrows(FeatureDisabledException.class, () -> queries.handle(new GetListingQuery(1L, 1L)));
    }

    @Test
    @DisplayName("Publica con el nombre del vendedor, rechaza contenido prohibido y limita a 20 activas")
    void publishRules() {
        ListingDto dto = publish(1L, ListingCategory.BOOK, "Cálculo");

        assertEquals("Alumno1", dto.sellerName());
        assertTrue(dto.mine());
        assertThrows(ProhibitedListingException.class, () -> publish(1L, ListingCategory.CLASS, "Hago tu tesis"));
        for (int i = 1; i < ListingCommandHandler.MAX_ACTIVE_PER_SELLER; i++) publish(1L, ListingCategory.BOOK, "Libro " + i);
        assertThrows(TooManyListingsException.class, () -> publish(1L, ListingCategory.BOOK, "Uno más"));
    }

    @Test
    @DisplayName("Solo ve lo de su universidad, sin bloqueados, y busca ignorando tildes y mayúsculas")
    void searchScopesAndFilters() {
        publish(1L, ListingCategory.BOOK, "Cálculo Stewart");
        publish(2L, ListingCategory.CALCULATOR, "Casio fx-991");
        publish(3L, ListingCategory.ROOM, "Cuarto cerca");
        when(moderation.isBlocked(4L, 3L)).thenReturn(true);
        when(profiles.universityOfStudent(5L)).thenReturn(Optional.of(77L));

        assertEquals(2, queries.handle(new SearchListingsQuery(4L, null, null)).size());
        assertEquals(List.of("Cálculo Stewart"), queries.handle(new SearchListingsQuery(4L, null, "CALCULO")).stream().map(ListingDto::title).toList());
        assertEquals(1, queries.handle(new SearchListingsQuery(4L, ListingCategory.CALCULATOR, null)).size());
        assertTrue(queries.handle(new SearchListingsQuery(5L, null, null)).isEmpty());
    }

    @Test
    @DisplayName("Un bloqueado o de otra universidad no la abre; el vendedor siempre ve la suya")
    void detailAccess() {
        Long id = publish(1L, ListingCategory.BOOK, "Libro").id();
        when(moderation.isBlocked(2L, 1L)).thenReturn(true);
        when(profiles.universityOfStudent(3L)).thenReturn(Optional.of(77L));

        assertThrows(ListingNotFoundException.class, () -> queries.handle(new GetListingQuery(id, 2L)));
        assertThrows(ListingNotFoundException.class, () -> queries.handle(new GetListingQuery(id, 3L)));
        assertEquals(id, queries.handle(new GetListingQuery(id, 4L)).id());
        commands.markSold(new ManageListingCommand(id, 1L));
        assertEquals(ListingStatus.SOLD, queries.handle(new GetListingQuery(id, 1L)).status());
        assertThrows(ListingNotFoundException.class, () -> queries.handle(new GetListingQuery(id, 4L)));
        assertEquals(1, queries.handle(new MyListingsQuery(1L)).size());
    }

    @Test
    @DisplayName("Solo el vendedor la marca vendida o la retira")
    void onlySellerManages() {
        Long id = publish(1L, ListingCategory.BOOK, "Libro").id();

        assertThrows(ListingNotYoursException.class, () -> commands.markSold(new ManageListingCommand(id, 2L)));
        assertThrows(ListingNotYoursException.class, () -> commands.remove(new ManageListingCommand(id, 2L)));
        commands.remove(new ManageListingCommand(id, 1L));
        assertEquals(ListingStatus.REMOVED, store.get(id).getStatus());
        assertThrows(ListingNotFoundException.class, () -> commands.markSold(new ManageListingCommand(99L, 1L)));
    }

    @Test
    @DisplayName("Tres reportes distintos ocultan la publicación; no se reporta lo propio ni dos veces")
    void reportsHideAfterThree() {
        Long id = publish(1L, ListingCategory.BOOK, "Libro").id();

        assertThrows(IllegalArgumentException.class, () -> commands.report(new ReportListingCommand(id, 1L, ReportReason.SCAM, null)));
        commands.report(new ReportListingCommand(id, 2L, ReportReason.SCAM, "Pide adelanto"));
        assertThrows(AlreadyReportedException.class, () -> commands.report(new ReportListingCommand(id, 2L, ReportReason.SPAM, null)));
        commands.report(new ReportListingCommand(id, 3L, ReportReason.SPAM, null));
        assertEquals(ListingStatus.ACTIVE, store.get(id).getStatus());
        commands.report(new ReportListingCommand(id, 4L, ReportReason.INAPPROPRIATE, null));

        assertEquals(ListingStatus.HIDDEN, store.get(id).getStatus());
        assertTrue(queries.handle(new SearchListingsQuery(5L, null, null)).isEmpty());
        assertEquals(1, queries.handle(new MyListingsQuery(1L)).size());
    }
}
