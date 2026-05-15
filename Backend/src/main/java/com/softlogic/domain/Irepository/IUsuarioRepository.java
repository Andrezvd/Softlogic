package com.softlogic.domain.Irepository;

import com.softlogic.infraestructure.db.UsuarioEntity;

import java.util.Optional;

public interface IUsuarioRepository {
    UsuarioEntity save(UsuarioEntity usuario);
    Optional<UsuarioEntity> findById(Long id);
    Optional<UsuarioEntity> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByDocumento(String documento);
}
