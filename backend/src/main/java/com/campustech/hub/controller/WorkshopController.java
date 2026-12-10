package com.campustech.hub.controller;

import com.campustech.hub.dto.*;
import com.campustech.hub.model.WorkshopStatus;
import com.campustech.hub.service.EnrollmentService;
import com.campustech.hub.service.WorkshopService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workshops")
@Tag(name = "Talleres", description = "CRUD de talleres e inscripciones")
@SecurityRequirement(name = "bearerAuth")
public class WorkshopController {

    private final WorkshopService workshopService;
    private final EnrollmentService enrollmentService;

    public WorkshopController(WorkshopService workshopService, EnrollmentService enrollmentService) {
        this.workshopService = workshopService;
        this.enrollmentService = enrollmentService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crear taller (ADMIN)")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Taller creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "403", description = "Sin permisos")})
    public ResponseEntity<WorkshopResponse> create(@Valid @RequestBody WorkshopRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(workshopService.create(request));
    }

    @GetMapping
    @Operation(summary = "Listar talleres, con filtros opcionales por estado y categoría")
    public List<WorkshopResponse> list(@RequestParam(required = false) WorkshopStatus status,
                                       @RequestParam(required = false) String category) {
        return workshopService.list(status, category);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener taller por id")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "404", description = "No existe")})
    public WorkshopResponse getById(@PathVariable Long id) {
        return workshopService.getById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizar taller (ADMIN)")
    public WorkshopResponse update(@PathVariable Long id, @Valid @RequestBody WorkshopRequest request) {
        return workshopService.update(id, request);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Cambiar estado del taller (ADMIN)")
    public WorkshopResponse updateStatus(@PathVariable Long id,
                                         @Valid @RequestBody WorkshopStatusRequest request) {
        return workshopService.updateStatus(id, request.status());
    }

    @PostMapping("/{id}/enroll")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Inscribirse en un taller (USER)")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Inscripción creada"),
            @ApiResponse(responseCode = "404", description = "Taller no existe"),
            @ApiResponse(responseCode = "409", description = "Sin cupo, duplicada o taller no programado")})
    public ResponseEntity<EnrollmentResponse> enroll(@PathVariable Long id, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(enrollmentService.enroll(id, auth.getName()));
    }

    @DeleteMapping("/{id}/enroll")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Cancelar inscripción (USER)")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Cancelada"),
            @ApiResponse(responseCode = "404", description = "No inscrito o taller inexistente"),
            @ApiResponse(responseCode = "409", description = "Taller no programado")})
    public ResponseEntity<Void> cancel(@PathVariable Long id, Authentication auth) {
        enrollmentService.cancel(id, auth.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/enrollments")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Inscritos de un taller (ADMIN)")
    public List<EnrollmentResponse> enrollments(@PathVariable Long id) {
        return enrollmentService.byWorkshop(id);
    }
}
