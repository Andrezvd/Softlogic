package com.softlogic.domain.Irepository;

import com.softlogic.infraestructure.db.AuditoriaCitaEntity;

import java.util.List;

public interface IAuditoriaCitaRepository {
    AuditoriaCitaEntity save(AuditoriaCitaEntity auditoria);
    List<AuditoriaCitaEntity> findByCitaId(Long citaId);
}
