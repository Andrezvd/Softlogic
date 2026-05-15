package com.softlogic.infraestructure.controller.rest.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AgendarCitaRequest {
    @NotNull(message = "El ID del médico es obligatorio")
    private Long medicoId;

    @NotNull(message = "La fecha de inicio es obligatoria")
    @Future(message = "La fecha debe ser futura")
    private LocalDateTime fechaInicio;

    private String motivo;
}
