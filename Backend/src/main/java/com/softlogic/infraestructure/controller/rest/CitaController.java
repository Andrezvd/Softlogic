package com.softlogic.infraestructure.controller.rest;

import com.softlogic.aplication.Services.CitaService;
import com.softlogic.domain.model.Cita;
import com.softlogic.domain.model.EstadoCita;
import com.softlogic.infraestructure.controller.rest.dto.AgendarCitaRequest;
import com.softlogic.infraestructure.controller.rest.dto.CambioEstadoRequest;
import com.softlogic.infraestructure.controller.rest.dto.ReagendarRequest;
import com.softlogic.infraestructure.db.AuditoriaCitaEntity;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/citas")
@RequiredArgsConstructor
public class CitaController {

    private final CitaService citaService;

    @PostMapping
    public ResponseEntity<?> agendar(
            @Valid @RequestBody AgendarCitaRequest request,
            @RequestAttribute Long usuarioId) {
        try {
            Cita cita = citaService.agendar(
                    usuarioId,
                    request.getMedicoId(),
                    request.getFechaInicio(),
                    request.getMotivo()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(cita);
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<Cita>> listarMisCitas(
            @RequestAttribute Long usuarioId,
            @RequestParam(required = false) EstadoCita estado,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return ResponseEntity.ok(citaService.listarMisCitas(usuarioId, estado, fecha));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> detalle(@PathVariable Long id) {
        Optional<Cita> cita = citaService.detalleCita(id);
        if (cita.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        List<AuditoriaCitaEntity> auditoria = citaService.obtenerAuditoria(id);
        return ResponseEntity.ok(Map.of(
                "cita", cita.get(),
                "auditoria", auditoria
        ));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstado(
            @PathVariable Long id,
            @Valid @RequestBody CambioEstadoRequest request,
            @RequestAttribute Long usuarioId) {
        try {
            Cita cita = citaService.cambiarEstado(id, request.getNuevoEstado(), usuarioId, request.getComentario());
            return ResponseEntity.ok(cita);
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}/reagendar")
    public ResponseEntity<?> reagendar(
            @PathVariable Long id,
            @Valid @RequestBody ReagendarRequest request,
            @RequestAttribute Long usuarioId) {
        try {
            Cita cita = citaService.reagendar(id, request.getNuevaFechaInicio(), usuarioId);
            return ResponseEntity.ok(cita);
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        }
    }
}
