package com.softlogic.domain.Irepository;

import com.softlogic.infraestructure.db.EspecialidadEntity;

import java.util.List;
import java.util.Optional;

public interface IEspecialidadRepository {
    List<EspecialidadEntity> findAll();
    Optional<EspecialidadEntity> findById(Long id);
}
