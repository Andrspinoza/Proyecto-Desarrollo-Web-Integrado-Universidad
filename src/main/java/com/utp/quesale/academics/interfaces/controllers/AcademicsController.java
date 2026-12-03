package com.utp.quesale.academics.interfaces.controllers;

import com.utp.quesale.academics.application.dtos.AcademicDtos.CatalogDto;
import com.utp.quesale.academics.application.dtos.AcademicDtos.MaterialDto;
import com.utp.quesale.academics.application.dtos.AcademicDtos.MaterialFileDto;
import com.utp.quesale.academics.application.dtos.AcademicDtos.ProfessorDetailDto;
import com.utp.quesale.academics.application.dtos.AcademicDtos.ProfessorRankingDto;
import com.utp.quesale.academics.application.handlers.AcademicCommandHandler;
import com.utp.quesale.academics.application.handlers.AcademicQueryHandler;
import com.utp.quesale.academics.domain.services.ProfessorRanking;
import com.utp.quesale.academics.domain.valueobjects.MaterialKind;
import com.utp.quesale.academics.domain.valueobjects.ReportReason;
import com.utp.quesale.academics.domain.valueobjects.ReportTarget;
import com.utp.quesale.shared.interfaces.rest.RequestHeaders;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/academics")
@Tag(name = "Academics", description = "Material de clases y resenas de profesores de mi universidad")
public class AcademicsController {
    private final AcademicCommandHandler commands;
    private final AcademicQueryHandler queries;

    public AcademicsController(AcademicCommandHandler commands, AcademicQueryHandler queries) {
        this.commands = commands;
        this.queries = queries;
    }

    public record NameResource(@NotBlank @Size(max = 80) String name) {
    }

    public record ReviewResource(@NotNull @Min(1) @Max(5) Integer rating, @NotNull @Min(1) @Max(5) Integer difficulty,
                                 Long courseId, @NotBlank @Size(max = 500) String text) {
    }

    public record ReportResource(@NotNull ReportTarget target, @NotNull Long targetId, @NotNull ReportReason reason) {
    }

    @GetMapping("/courses")
    @Operation(summary = "Cursos de mi universidad", description = "Filtro opcional q.")
    public List<CatalogDto> courses(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId,
                                    @RequestParam(value = "q", required = false) String text) {
        return queries.courses(studentId, text);
    }

    @PostMapping("/courses")
    @Operation(summary = "Agregar un curso", description = "Si ya existe con el mismo nombre, devuelve el existente.")
    public CatalogDto addCourse(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId, @Valid @RequestBody NameResource resource) {
        return commands.addCourse(studentId, resource.name());
    }

    @GetMapping("/professors")
    @Operation(summary = "Profesores de mi universidad", description = "Filtro opcional q.")
    public List<CatalogDto> professors(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId,
                                       @RequestParam(value = "q", required = false) String text) {
        return queries.professors(studentId, text);
    }

    @PostMapping("/professors")
    @Operation(summary = "Agregar un profesor con su nombre real", description = "Si ya existe con el mismo nombre, devuelve el existente.")
    public CatalogDto addProfessor(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId, @Valid @RequestBody NameResource resource) {
        return commands.addProfessor(studentId, resource.name());
    }

    @GetMapping("/professors/ranking")
    @Operation(summary = "Ranking de profesores de tu universidad", description = "BEST ordena por estrellas con un ajuste para pocas resenas; EASIEST por menor dificultad. Se puede filtrar por curso.")
    public List<ProfessorRankingDto> ranking(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId,
                                             @RequestParam(value = "courseId", required = false) Long courseId,
                                             @RequestParam(value = "order", required = false) ProfessorRanking.Order order) {
        return queries.ranking(studentId, courseId, order);
    }

    @GetMapping("/professors/{id}")
    @Operation(summary = "Profesor con su promedio y sus resenas", description = "Las resenas no muestran a su autor.")
    public ProfessorDetailDto professor(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId, @PathVariable Long id) {
        return queries.professor(studentId, id);
    }

    @PostMapping("/professors/{id}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Resenar a un profesor", description = "Una por persona y profesor; calificacion y dificultad de 1 a 5.")
    public void review(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId, @PathVariable Long id,
                       @Valid @RequestBody ReviewResource resource) {
        commands.reviewProfessor(studentId, id, resource.courseId(), resource.rating(), resource.difficulty(), resource.text());
    }

    @GetMapping("/materials")
    @Operation(summary = "Material de mi universidad", description = "Filtros opcionales courseId y professorId.")
    public List<MaterialDto> materials(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId,
                                       @RequestParam(value = "courseId", required = false) Long courseId,
                                       @RequestParam(value = "professorId", required = false) Long professorId) {
        return queries.materials(studentId, courseId, professorId);
    }

    @PostMapping(value = "/materials", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Compartir material", description = "PDF, JPEG o PNG de hasta 1 MB en `file`.")
    public ResponseEntity<Void> share(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId,
                                      @RequestParam("courseId") Long courseId,
                                      @RequestParam(value = "professorId", required = false) Long professorId,
                                      @RequestParam("kind") MaterialKind kind, @RequestParam("title") String title,
                                      @RequestParam(value = "description", required = false) String description,
                                      @RequestParam("file") MultipartFile file) {
        Long id = commands.shareMaterial(studentId, courseId, professorId, kind, title, description, bytesOf(file));
        return ResponseEntity.created(URI.create("/api/v1/academics/materials/" + id)).build();
    }

    @GetMapping("/materials/{id}/file")
    @Operation(summary = "Descargar un material")
    public ResponseEntity<byte[]> file(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId, @PathVariable Long id) {
        MaterialFileDto file = queries.file(studentId, id);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(file.contentType()))
                .cacheControl(CacheControl.noStore()).header("X-Content-Type-Options", "nosniff").body(file.data());
    }

    @DeleteMapping("/materials/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Retirar mi material")
    public void remove(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId, @PathVariable Long id) {
        commands.removeMaterial(studentId, id);
    }

    @PostMapping("/reports")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Reportar un material o una resena", description = "Tres reportes ocultan un material; dos, una resena.")
    public void report(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId, @Valid @RequestBody ReportResource resource) {
        commands.report(studentId, resource.target(), resource.targetId(), resource.reason());
    }

    private static byte[] bytesOf(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException ex) {
            throw new IllegalArgumentException("The file could not be read");
        }
    }
}
