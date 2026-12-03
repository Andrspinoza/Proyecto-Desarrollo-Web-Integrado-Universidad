package com.utp.quesale.marketplace.interfaces;

import com.utp.quesale.marketplace.application.commands.ManageListingCommand;
import com.utp.quesale.marketplace.application.commands.PublishListingCommand;
import com.utp.quesale.marketplace.application.commands.ReportListingCommand;
import com.utp.quesale.marketplace.application.dtos.ListingDto;
import com.utp.quesale.marketplace.application.handlers.commands.ListingCommandHandler;
import com.utp.quesale.marketplace.application.handlers.queries.ListingQueryHandler;
import com.utp.quesale.marketplace.application.queries.GetListingQuery;
import com.utp.quesale.marketplace.application.queries.MyListingsQuery;
import com.utp.quesale.marketplace.application.queries.SearchListingsQuery;
import com.utp.quesale.marketplace.domain.exceptions.AlreadyReportedException;
import com.utp.quesale.marketplace.domain.exceptions.ListingNotFoundException;
import com.utp.quesale.marketplace.domain.exceptions.ListingNotYoursException;
import com.utp.quesale.marketplace.domain.exceptions.ProhibitedListingException;
import com.utp.quesale.marketplace.domain.valueobjects.ListingCategory;
import com.utp.quesale.marketplace.domain.valueobjects.ListingStatus;
import com.utp.quesale.marketplace.domain.valueobjects.ReportReason;
import com.utp.quesale.marketplace.interfaces.controllers.ListingsController;
import com.utp.quesale.shared.interfaces.rest.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.time.Instant;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ListingsControllerTest {
    private static final Instant NOW = Instant.parse("2026-12-01T12:00:00Z");
    private static final ListingDto BOOK = new ListingDto(5L, 1L, "Ana", ListingCategory.BOOK, "Cálculo", "Casi nuevo", 6000,
            ListingStatus.ACTIVE, true, NOW, java.util.List.of("calculo"), java.util.List.of());

    private final ListingCommandHandler commands = mock(ListingCommandHandler.class);
    private final ListingQueryHandler queries = mock(ListingQueryHandler.class);
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(new ListingsController(commands, queries))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    @DisplayName("POST publica y responde 201 con Location")
    void publishes() throws Exception {
        when(commands.publish(new PublishListingCommand(1L, ListingCategory.BOOK, "Cálculo", "Casi nuevo", 6000))).thenReturn(BOOK);

        mockMvc.perform(post("/api/v1/listings").header("X-Student-Id", 1).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"category\":\"BOOK\",\"title\":\"Cálculo\",\"description\":\"Casi nuevo\",\"priceCents\":6000}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/listings/5"))
                .andExpect(jsonPath("$.sellerName").value("Ana"))
                .andExpect(jsonPath("$.mine").value(true))
                .andExpect(jsonPath("$.tags[0]").value("calculo"));
    }

    @Test
    @DisplayName("Valida el cuerpo: sin título, precio negativo o categoría inexistente dan 400")
    void validatesBody() throws Exception {
        for (String body : List.of(
                "{\"category\":\"BOOK\",\"title\":\" \",\"priceCents\":100}",
                "{\"category\":\"BOOK\",\"title\":\"Libro\",\"priceCents\":-1}",
                "{\"category\":\"CARS\",\"title\":\"Libro\",\"priceCents\":1}",
                "{\"category\":\"BOOK\",\"title\":\"Libro\"}")) {
            mockMvc.perform(post("/api/v1/listings").header("X-Student-Id", 1).contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest());
        }
    }

    @Test
    @DisplayName("GET busca con filtros y GET /mine lista las mías")
    void searchesAndListsMine() throws Exception {
        when(queries.handle(new SearchListingsQuery(1L, ListingCategory.BOOK, "calc"))).thenReturn(List.of(BOOK));
        when(queries.handle(new MyListingsQuery(1L))).thenReturn(List.of(BOOK));

        mockMvc.perform(get("/api/v1/listings").param("category", "BOOK").param("q", "calc").header("X-Student-Id", 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Cálculo"));
        mockMvc.perform(get("/api/v1/listings/mine").header("X-Student-Id", 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(5));
    }

    @Test
    @DisplayName("PATCH sold, DELETE y reporte responden y mandan los comandos")
    void managesAndReports() throws Exception {
        when(commands.markSold(new ManageListingCommand(5L, 1L))).thenReturn(BOOK);

        mockMvc.perform(patch("/api/v1/listings/5/sold").header("X-Student-Id", 1)).andExpect(status().isOk());
        mockMvc.perform(delete("/api/v1/listings/5").header("X-Student-Id", 1)).andExpect(status().isNoContent());
        mockMvc.perform(post("/api/v1/listings/5/reports").header("X-Student-Id", 2).contentType(MediaType.APPLICATION_JSON)
                .content("{\"reason\":\"SCAM\",\"details\":\"Pide adelanto\"}")).andExpect(status().isNoContent());

        verify(commands).remove(new ManageListingCommand(5L, 1L));
        verify(commands).report(new ReportListingCommand(5L, 2L, ReportReason.SCAM, "Pide adelanto"));
    }

    @Test
    @DisplayName("Mapea los errores: prohibido 409, ajeno 403, inexistente 404 y repetido 409")
    void mapsErrors() throws Exception {
        when(commands.publish(any())).thenThrow(new ProhibitedListingException());
        doThrow(new ListingNotYoursException(5L)).when(commands).remove(new ManageListingCommand(5L, 2L));
        when(queries.handle(new GetListingQuery(99L, 1L))).thenThrow(new ListingNotFoundException(99L));
        doThrow(new AlreadyReportedException()).when(commands).report(new ReportListingCommand(5L, 3L, ReportReason.SPAM, null));

        mockMvc.perform(post("/api/v1/listings").header("X-Student-Id", 1).contentType(MediaType.APPLICATION_JSON)
                .content("{\"category\":\"CLASS\",\"title\":\"Clases\",\"priceCents\":100}")).andExpect(status().isConflict());
        mockMvc.perform(delete("/api/v1/listings/5").header("X-Student-Id", 2)).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/listings/99").header("X-Student-Id", 1)).andExpect(status().isNotFound());
        mockMvc.perform(post("/api/v1/listings/5/reports").header("X-Student-Id", 3).contentType(MediaType.APPLICATION_JSON)
                .content("{\"reason\":\"SPAM\"}")).andExpect(status().isConflict());
    }
}
