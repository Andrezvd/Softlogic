package com.softlogic.infraestructure.mappers;

import com.softlogic.domain.model.Cita;
import com.softlogic.infraestructure.db.CitaEntity;
import org.springframework.stereotype.Component;

@Component
public class CitaMapper {

    public CitaEntity toEntity(Cita dominio) {
        if (dominio == null) return null;
        return CitaEntity.builder()
                .id(dominio.getId())
                .fechaInicio(dominio.getFechaInicio())
                .fechaFin(dominio.getFechaFin())
                .estado(dominio.getEstado())
                .motivo(dominio.getMotivo())
                .createdAt(dominio.getCreatedAt())
                .updatedAt(dominio.getUpdatedAt())
                .build();
    }

    public Cita toDomain(CitaEntity entity) {
        if (entity == null) return null;
        return Cita.builder()
                .id(entity.getId())
                .pacienteId(entity.getPaciente().getId())
                .medicoId(entity.getMedico().getId())
                .fechaInicio(entity.getFechaInicio())
                .fechaFin(entity.getFechaFin())
                .estado(entity.getEstado())
                .motivo(entity.getMotivo())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
