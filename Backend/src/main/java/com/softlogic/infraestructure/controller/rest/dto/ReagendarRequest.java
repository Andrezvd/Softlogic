package com.softlogic.infraestructure.controller.rest.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReagendarRequest {
    @NotNull(message = "La nueva fecha de inicio es obligatoria")
    @Future(message = "La nueva fecha debe ser futura")
    private LocalDateTime nuevaFechaInicio;
}
