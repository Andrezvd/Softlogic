package com.softlogic.infraestructure.repository;

import com.softlogic.infraestructure.db.MedicoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MedicoJpaRepository extends JpaRepository<MedicoEntity, Long> {
    List<MedicoEntity> findByEspecialidadId(Long especialidadId);
    List<MedicoEntity> findByActivoTrue();
}
