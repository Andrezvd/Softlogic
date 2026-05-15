package com.softlogic.domain.Irepository;

import com.softlogic.infraestructure.db.MedicoEntity;

import java.util.List;
import java.util.Optional;

public interface IMedicoRepository {
    List<MedicoEntity> findAll();
    List<MedicoEntity> findByEspecialidadId(Long especialidadId);
    Optional<MedicoEntity> findById(Long id);
}
