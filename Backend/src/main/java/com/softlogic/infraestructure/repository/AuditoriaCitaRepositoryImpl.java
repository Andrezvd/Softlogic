package com.softlogic.infraestructure.repository;

import com.softlogic.domain.Irepository.IAuditoriaCitaRepository;
import com.softlogic.infraestructure.db.AuditoriaCitaEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class AuditoriaCitaRepositoryImpl implements IAuditoriaCitaRepository {

    private final AuditoriaCitaJpaRepository jpaRepository;

    @Override
    public AuditoriaCitaEntity save(AuditoriaCitaEntity auditoria) {
        return jpaRepository.save(auditoria);
    }

    @Override
    public List<AuditoriaCitaEntity> findByCitaId(Long citaId) {
        return jpaRepository.findByCitaIdOrderByFechaAsc(citaId);
    }
}
