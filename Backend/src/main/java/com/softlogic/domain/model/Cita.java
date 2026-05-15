package com.softlogic.domain.model;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cita {
    private Long id;
    private Long pacienteId;
    private Long medicoId;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
    private EstadoCita estado;
    private String motivo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
