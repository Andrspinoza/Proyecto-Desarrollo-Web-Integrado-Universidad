package com.utp.quesale.subscriptions.interfaces.controllers;

import com.utp.quesale.subscriptions.domain.valueobjects.Plan;
import com.utp.quesale.subscriptions.interfaces.assemblers.SubscriptionResourceAssembler;
import com.utp.quesale.subscriptions.interfaces.resources.PlanResource;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/v1/plans")
@Tag(name = "Plans", description = "Planes con sus precios y límites (-1 = sin límite)")
public class PlansController {

    @GetMapping
    @Operation(summary = "Listar los planes con precios y límites")
    public List<PlanResource> findAll() {
        return Arrays.stream(Plan.values()).map(SubscriptionResourceAssembler::toResource).toList();
    }
}
