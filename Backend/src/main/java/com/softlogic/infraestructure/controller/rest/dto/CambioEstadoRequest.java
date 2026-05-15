package com.softlogic.infraestructure.controller.rest.dto;

import com.softlogic.domain.model.EstadoCita;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CambioEstadoRequest {
    @NotNull(message = "El nuevo estado es obligatorio")
    private EstadoCita nuevoEstado;

    private String comentario;
}
