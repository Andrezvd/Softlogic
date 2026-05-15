package com.softlogic.infraestructure.repository;

import com.softlogic.domain.Irepository.IUsuarioRepository;
import com.softlogic.infraestructure.db.UsuarioEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class UsuarioRepositoryImpl implements IUsuarioRepository {

    private final UsuarioJpaRepository jpaRepository;

    @Override
    public UsuarioEntity save(UsuarioEntity usuario) {
        return jpaRepository.save(usuario);
    }

    @Override
    public Optional<UsuarioEntity> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public Optional<UsuarioEntity> findByEmail(String email) {
        return jpaRepository.findByEmail(email);
    }

    @Override
    public boolean existsByEmail(String email) {
        return jpaRepository.existsByEmail(email);
    }

    @Override
    public boolean existsByDocumento(String documento) {
        return jpaRepository.existsByDocumento(documento);
    }
}
