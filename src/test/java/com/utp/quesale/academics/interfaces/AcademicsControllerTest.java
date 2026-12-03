package com.utp.quesale.academics.interfaces;

import com.utp.quesale.academics.application.dtos.AcademicDtos.CatalogDto;
import com.utp.quesale.academics.application.dtos.AcademicDtos.MaterialDto;
import com.utp.quesale.academics.application.dtos.AcademicDtos.MaterialFileDto;
import com.utp.quesale.academics.application.dtos.AcademicDtos.ProfessorDetailDto;
import com.utp.quesale.academics.application.dtos.AcademicDtos.ReviewDto;
import com.utp.quesale.academics.application.handlers.AcademicCommandHandler;
import com.utp.quesale.academics.application.handlers.AcademicQueryHandler;
import com.utp.quesale.academics.domain.exceptions.DuplicateAcademicException;
import com.utp.quesale.academics.domain.exceptions.UnsafeAcademicTextException;
import com.utp.quesale.academics.domain.valueobjects.MaterialKind;
import com.utp.quesale.academics.domain.valueobjects.ReportReason;
import com.utp.quesale.academics.domain.valueobjects.ReportTarget;
import com.utp.quesale.academics.interfaces.controllers.AcademicsController;
import com.utp.quesale.shared.interfaces.rest.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.time.Instant;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AcademicsControllerTest {
    private static final Instant NOW = Instant.parse("2026-12-02T12:00:00Z");
    private static final byte[] PDF = {'%', 'P', 'D', 'F'};

    private final AcademicCommandHandler commands = mock(AcademicCommandHandler.class);
    private final AcademicQueryHandler queries = mock(AcademicQueryHandler.class);
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(new AcademicsController(commands, queries))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    @DisplayName("Lista y agrega cursos y profesores")
    void catalog() throws Exception {
        when(queries.courses(1L, "calc")).thenReturn(List.of(new CatalogDto(3L, "Cálculo I")));
        when(commands.addProfessor(1L, "Ramón Pérez")).thenReturn(new CatalogDto(4L, "Ramón Pérez"));

        mockMvc.perform(get("/api/v1/academics/courses").param("q", "calc").header("X-Student-Id", 1))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].name").value("Cálculo I"));
        mockMvc.perform(post("/api/v1/academics/professors").header("X-Student-Id", 1).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Ramón Pérez\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(4));
        mockMvc.perform(post("/api/v1/academics/courses").header("X-Student-Id", 1).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\" \"}")).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("El ranking de profesores acepta orden y curso")
    void ranking() throws Exception {
        when(queries.ranking(1L, 3L, com.utp.quesale.academics.domain.services.ProfessorRanking.Order.EASIEST)).thenReturn(List.of(
                new com.utp.quesale.academics.application.dtos.AcademicDtos.ProfessorRankingDto(4L, "Ramón Pérez", 4.7, 4.3, 3, true)));

        mockMvc.perform(get("/api/v1/academics/professors/ranking").param("order", "EASIEST").param("courseId", "3").header("X-Student-Id", 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Ramón Pérez"))
                .andExpect(jsonPath("$[0].recommended").value(true));
    }

    @Test
    @DisplayName("El detalle del profesor trae su nombre y reseñas sin autor")
    void professorDetail() throws Exception {
        when(queries.professor(1L, 4L)).thenReturn(new ProfessorDetailDto(4L, "Ramón Pérez", 4.5, 3.0, 2,
                List.of(new ReviewDto(9L, 5, 3, "Explica muy bien", "Cálculo I", false, NOW))));

        mockMvc.perform(get("/api/v1/academics/professors/4").header("X-Student-Id", 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ramón Pérez"))
                .andExpect(jsonPath("$.averageRating").value(4.5))
                .andExpect(jsonPath("$.reviews[0].authorId").doesNotExist());
    }

    @Test
    @DisplayName("Reseñar valida rango, responde 201, y la segunda vez da 409; texto inseguro tambien 409")
    void reviews() throws Exception {
        mockMvc.perform(post("/api/v1/academics/professors/4/reviews").header("X-Student-Id", 1).contentType(MediaType.APPLICATION_JSON)
                .content("{\"rating\":5,\"difficulty\":3,\"text\":\"Explica muy bien\"}")).andExpect(status().isCreated());
        verify(commands).reviewProfessor(1L, 4L, null, 5, 3, "Explica muy bien");
        mockMvc.perform(post("/api/v1/academics/professors/4/reviews").header("X-Student-Id", 1).contentType(MediaType.APPLICATION_JSON)
                .content("{\"rating\":6,\"difficulty\":3,\"text\":\"Explica muy bien\"}")).andExpect(status().isBadRequest());
        when(commands.reviewProfessor(2L, 4L, null, 1, 1, "Otra vez lo mismo")).thenThrow(new DuplicateAcademicException("dup"));
        mockMvc.perform(post("/api/v1/academics/professors/4/reviews").header("X-Student-Id", 2).contentType(MediaType.APPLICATION_JSON)
                .content("{\"rating\":1,\"difficulty\":1,\"text\":\"Otra vez lo mismo\"}")).andExpect(status().isConflict());
        when(commands.reviewProfessor(3L, 4L, null, 1, 1, "Es un imbecil total")).thenThrow(new UnsafeAcademicTextException("no"));
        mockMvc.perform(post("/api/v1/academics/professors/4/reviews").header("X-Student-Id", 3).contentType(MediaType.APPLICATION_JSON)
                .content("{\"rating\":1,\"difficulty\":1,\"text\":\"Es un imbecil total\"}")).andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Comparte, lista, descarga y retira material")
    void materials() throws Exception {
        when(commands.shareMaterial(eq(1L), eq(3L), eq(null), eq(MaterialKind.NOTES), eq("Apuntes"), eq(null), any())).thenReturn(7L);
        when(queries.materials(1L, 3L, null)).thenReturn(List.of(new MaterialDto(7L, 3L, "Cálculo I", null, null, MaterialKind.NOTES,
                "Apuntes", "", "application/pdf", true, NOW)));
        when(queries.file(2L, 7L)).thenReturn(new MaterialFileDto(PDF, "application/pdf", "Apuntes"));

        mockMvc.perform(multipart("/api/v1/academics/materials").file(new MockMultipartFile("file", "a.pdf", "application/pdf", PDF))
                        .param("courseId", "3").param("kind", "NOTES").param("title", "Apuntes").header("X-Student-Id", 1))
                .andExpect(status().isCreated()).andExpect(header().string("Location", "/api/v1/academics/materials/7"));
        mockMvc.perform(get("/api/v1/academics/materials").param("courseId", "3").header("X-Student-Id", 1))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].courseName").value("Cálculo I"))
                .andExpect(jsonPath("$[0].uploaderId").doesNotExist());
        mockMvc.perform(get("/api/v1/academics/materials/7/file").header("X-Student-Id", 2))
                .andExpect(status().isOk()).andExpect(content().contentType("application/pdf")).andExpect(content().bytes(PDF));
        mockMvc.perform(delete("/api/v1/academics/materials/7").header("X-Student-Id", 1)).andExpect(status().isNoContent());
        verify(commands).removeMaterial(1L, 7L);
    }

    @Test
    @DisplayName("Reportar manda el objetivo y el motivo")
    void reports() throws Exception {
        mockMvc.perform(post("/api/v1/academics/reports").header("X-Student-Id", 2).contentType(MediaType.APPLICATION_JSON)
                .content("{\"target\":\"REVIEW\",\"targetId\":9,\"reason\":\"OFFENSIVE\"}")).andExpect(status().isNoContent());
        verify(commands).report(2L, ReportTarget.REVIEW, 9L, ReportReason.OFFENSIVE);
        mockMvc.perform(post("/api/v1/academics/reports").header("X-Student-Id", 2).contentType(MediaType.APPLICATION_JSON)
                .content("{\"target\":\"REVIEW\",\"targetId\":9}")).andExpect(status().isBadRequest());
    }
}
