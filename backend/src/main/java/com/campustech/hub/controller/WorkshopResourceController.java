package com.campustech.hub.controller;

import com.campustech.hub.dto.WorkshopResourceRequest;
import com.campustech.hub.dto.WorkshopResourceResponse;
import com.campustech.hub.service.WorkshopResourceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/workshops/{workshopId}/resources")
@Tag(name = "Recursos de talleres")
@SecurityRequirement(name = "bearerAuth")
public class WorkshopResourceController {

    private final WorkshopResourceService resourceService;

    public WorkshopResourceController(WorkshopResourceService resourceService) {
        this.resourceService = resourceService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Agregar material de apoyo a un taller")
    public ResponseEntity<WorkshopResourceResponse> addResource(
            @PathVariable Long workshopId, @Valid @RequestBody WorkshopResourceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(resourceService.addResource(workshopId, request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Operation(summary = "Listar materiales de un taller")
    public ResponseEntity<List<WorkshopResourceResponse>> getResources(@PathVariable Long workshopId) {
        return ResponseEntity.ok(resourceService.getResourcesByWorkshop(workshopId));
    }
}
