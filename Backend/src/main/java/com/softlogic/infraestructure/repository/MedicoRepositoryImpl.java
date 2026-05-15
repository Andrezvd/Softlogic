package com.softlogic.infraestructure.repository;

import com.softlogic.domain.Irepository.IMedicoRepository;
import com.softlogic.infraestructure.db.MedicoEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MedicoRepositoryImpl implements IMedicoRepository {

    private final MedicoJpaRepository jpaRepository;

    @Override
    public List<MedicoEntity> findAll() {
        return jpaRepository.findByActivoTrue();
    }

    @Override
    public List<MedicoEntity> findByEspecialidadId(Long especialidadId) {
        return jpaRepository.findByEspecialidadId(especialidadId);
    }

    @Override
    public Optional<MedicoEntity> findById(Long id) {
        return jpaRepository.findById(id);
    }
}
