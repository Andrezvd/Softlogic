package com.softlogic.infraestructure.repository;

import com.softlogic.domain.Irepository.IEspecialidadRepository;
import com.softlogic.infraestructure.db.EspecialidadEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class EspecialidadRepositoryImpl implements IEspecialidadRepository {

    private final EspecialidadJpaRepository jpaRepository;

    @Override
    public List<EspecialidadEntity> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    public Optional<EspecialidadEntity> findById(Long id) {
        return jpaRepository.findById(id);
    }
}
