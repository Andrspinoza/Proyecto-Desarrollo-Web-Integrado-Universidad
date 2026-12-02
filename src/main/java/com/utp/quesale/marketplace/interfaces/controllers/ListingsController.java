package com.utp.quesale.marketplace.interfaces.controllers;

import com.utp.quesale.marketplace.application.commands.ManageListingCommand;
import com.utp.quesale.marketplace.application.commands.PublishListingCommand;
import com.utp.quesale.marketplace.application.commands.ReportListingCommand;
import com.utp.quesale.marketplace.application.handlers.commands.ListingCommandHandler;
import com.utp.quesale.marketplace.application.handlers.queries.ListingQueryHandler;
import com.utp.quesale.marketplace.application.queries.GetListingQuery;
import com.utp.quesale.marketplace.application.queries.MyListingsQuery;
import com.utp.quesale.marketplace.application.queries.SearchListingsQuery;
import com.utp.quesale.marketplace.domain.valueobjects.ListingCategory;
import com.utp.quesale.marketplace.interfaces.assemblers.ListingResourceAssembler;
import com.utp.quesale.marketplace.interfaces.resources.ListingResource;
import com.utp.quesale.marketplace.interfaces.resources.PublishListingResource;
import com.utp.quesale.marketplace.interfaces.resources.ReportListingResource;
import com.utp.quesale.shared.interfaces.rest.RequestHeaders;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/listings")
@Tag(name = "Marketplace", description = "Compraventa entre estudiantes de la misma universidad")
public class ListingsController {
    private final ListingCommandHandler commands;
    private final ListingQueryHandler queries;

    public ListingsController(ListingCommandHandler commands, ListingQueryHandler queries) {
        this.commands = commands;
        this.queries = queries;
    }

    @PostMapping
    @Operation(summary = "Publicar un articulo o servicio",
            description = "category: BOOK, CALCULATOR, LAB_COAT, ROOM o CLASS. El precio va en centimos de sol.")
    public ResponseEntity<ListingResource> publish(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId,
                                                   @Valid @RequestBody PublishListingResource resource) {
        ListingResource created = ListingResourceAssembler.toResource(commands.publish(new PublishListingCommand(
                studentId, resource.category(), resource.title(), resource.description(), resource.priceCents())));
        return ResponseEntity.created(URI.create("/api/v1/listings/" + created.id())).body(created);
    }

    @GetMapping
    @Operation(summary = "Publicaciones activas de mi universidad", description = "Filtros opcionales: category y q.")
    public List<ListingResource> search(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId,
                                        @RequestParam(value = "category", required = false) ListingCategory category,
                                        @RequestParam(value = "q", required = false) String text) {
        return queries.handle(new SearchListingsQuery(studentId, category, text)).stream()
                .map(ListingResourceAssembler::toResource).toList();
    }

    @GetMapping("/mine")
    @Operation(summary = "Mis publicaciones, tambien las vendidas, retiradas u ocultas")
    public List<ListingResource> mine(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId) {
        return queries.handle(new MyListingsQuery(studentId)).stream().map(ListingResourceAssembler::toResource).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ver una publicacion")
    public ListingResource get(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId, @PathVariable Long id) {
        return ListingResourceAssembler.toResource(queries.handle(new GetListingQuery(id, studentId)));
    }

    @PatchMapping("/{id}/sold")
    @Operation(summary = "Marcar mi publicacion como vendida")
    public ListingResource sold(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId, @PathVariable Long id) {
        return ListingResourceAssembler.toResource(commands.markSold(new ManageListingCommand(id, studentId)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Retirar mi publicacion")
    public void remove(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId, @PathVariable Long id) {
        commands.remove(new ManageListingCommand(id, studentId));
    }

    @PostMapping("/{id}/reports")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Reportar una publicacion", description = "Con tres reportes distintos se oculta hasta que se revise.")
    public void report(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId, @PathVariable Long id,
                       @Valid @RequestBody ReportListingResource resource) {
        commands.report(new ReportListingCommand(id, studentId, resource.reason(), resource.details()));
    }
}
