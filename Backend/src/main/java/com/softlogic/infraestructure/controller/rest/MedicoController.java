package com.softlogic.infraestructure.controller.rest;

import com.softlogic.aplication.Services.CitaService;
import com.softlogic.domain.Irepository.IMedicoRepository;
import com.softlogic.infraestructure.db.MedicoEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/medicos")
@RequiredArgsConstructor
public class MedicoController {

    private final IMedicoRepository medicoRepository;
    private final CitaService citaService;

    @GetMapping
    public ResponseEntity<List<MedicoEntity>> listar(
            @RequestParam(required = false) Long especialidadId) {
        if (especialidadId != null) {
            return ResponseEntity.ok(medicoRepository.findByEspecialidadId(especialidadId));
        }
        return ResponseEntity.ok(medicoRepository.findAll());
    }

    @GetMapping("/{id}/disponibilidad")
    public ResponseEntity<?> disponibilidad(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        try {
            List<LocalDateTime> slots = citaService.obtenerDisponibilidad(id, fecha);
            return ResponseEntity.ok(slots);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        }
    }
}
