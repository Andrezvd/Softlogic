package com.softlogic.infraestructure.repository;

import com.softlogic.infraestructure.db.AuditoriaCitaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditoriaCitaJpaRepository extends JpaRepository<AuditoriaCitaEntity, Long> {
    List<AuditoriaCitaEntity> findByCitaIdOrderByFechaAsc(Long citaId);
}
