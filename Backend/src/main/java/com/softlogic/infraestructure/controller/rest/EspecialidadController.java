package com.softlogic.infraestructure.controller.rest;

import com.softlogic.domain.Irepository.IEspecialidadRepository;
import com.softlogic.infraestructure.db.EspecialidadEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/especialidades")
@RequiredArgsConstructor
public class EspecialidadController {

    private final IEspecialidadRepository especialidadRepository;

    @GetMapping
    public ResponseEntity<List<EspecialidadEntity>> listar() {
        return ResponseEntity.ok(especialidadRepository.findAll());
    }
}
