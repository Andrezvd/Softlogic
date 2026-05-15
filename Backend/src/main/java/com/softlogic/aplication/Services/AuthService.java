package com.softlogic.aplication.Services;

import com.softlogic.domain.Irepository.IUsuarioRepository;
import com.softlogic.domain.model.RolUsuario;
import com.softlogic.infraestructure.db.UsuarioEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final IUsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public Map<String, Object> registrar(String nombre, String email, String documento, String password) {
        if (usuarioRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("El email ya está registrado");
        }
        if (usuarioRepository.existsByDocumento(documento)) {
            throw new IllegalArgumentException("El documento ya está registrado");
        }

        UsuarioEntity usuario = UsuarioEntity.builder()
                .nombre(nombre)
                .email(email)
                .documento(documento)
                .passwordHash(passwordEncoder.encode(password))
                .rol(RolUsuario.PACIENTE)
                .build();

        UsuarioEntity saved = usuarioRepository.save(usuario);

        String token = jwtService.generateToken(saved.getId(), saved.getEmail(), saved.getRol().name());

        return Map.of(
                "token", token,
                "usuarioId", saved.getId(),
                "nombre", saved.getNombre(),
                "email", saved.getEmail(),
                "rol", saved.getRol().name()
        );
    }

    public Map<String, Object> login(String email, String password) {
        UsuarioEntity usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Credenciales inválidas"));

        if (!passwordEncoder.matches(password, usuario.getPasswordHash())) {
            throw new IllegalArgumentException("Credenciales inválidas");
        }

        String token = jwtService.generateToken(usuario.getId(), usuario.getEmail(), usuario.getRol().name());

        return Map.of(
                "token", token,
                "usuarioId", usuario.getId(),
                "nombre", usuario.getNombre(),
                "email", usuario.getEmail(),
                "rol", usuario.getRol().name()
        );
    }

    public Optional<UsuarioEntity> findById(Long id) {
        return usuarioRepository.findById(id);
    }
}
