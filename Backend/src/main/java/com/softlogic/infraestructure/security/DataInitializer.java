package com.softlogic.infraestructure.security;

import com.softlogic.domain.model.RolUsuario;
import com.softlogic.infraestructure.db.EspecialidadEntity;
import com.softlogic.infraestructure.db.MedicoEntity;
import com.softlogic.infraestructure.db.UsuarioEntity;
import com.softlogic.infraestructure.repository.EspecialidadJpaRepository;
import com.softlogic.infraestructure.repository.MedicoJpaRepository;
import com.softlogic.infraestructure.repository.UsuarioJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalTime;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UsuarioJpaRepository usuarioRepository;
    private final EspecialidadJpaRepository especialidadRepository;
    private final MedicoJpaRepository medicoRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Crear admin por defecto si no existe
        if (!usuarioRepository.existsByEmail("admin@clinica.com")) {
            UsuarioEntity admin = UsuarioEntity.builder()
                    .nombre("Admin Principal")
                    .email("admin@clinica.com")
                    .documento("00000000")
                    .passwordHash(passwordEncoder.encode("admin123"))
                    .rol(RolUsuario.ADMIN)
                    .build();
            usuarioRepository.save(admin);
            System.out.println("Admin creado: admin@clinica.com / admin123");
        }

        // Crear especialidades
        if (especialidadRepository.count() == 0) {
            EspecialidadEntity cardio = especialidadRepository.save(
                    EspecialidadEntity.builder().nombre("Cardiología").descripcion("Especialidad del corazón").build());
            EspecialidadEntity pediatria = especialidadRepository.save(
                    EspecialidadEntity.builder().nombre("Pediatría").descripcion("Especialidad infantil").build());
            EspecialidadEntity dermatologia = especialidadRepository.save(
                    EspecialidadEntity.builder().nombre("Dermatología").descripcion("Especialidad de la piel").build());

            // Crear médicos
            medicoRepository.save(MedicoEntity.builder()
                    .nombre("Dr. Juan Pérez")
                    .especialidad(cardio)
                    .horarioInicio(LocalTime.of(8, 0))
                    .horarioFin(LocalTime.of(17, 0))
                    .activo(true)
                    .build());

            medicoRepository.save(MedicoEntity.builder()
                    .nombre("Dra. María García")
                    .especialidad(pediatria)
                    .horarioInicio(LocalTime.of(9, 0))
                    .horarioFin(LocalTime.of(18, 0))
                    .activo(true)
                    .build());

            medicoRepository.save(MedicoEntity.builder()
                    .nombre("Dr. Carlos López")
                    .especialidad(dermatologia)
                    .horarioInicio(LocalTime.of(10, 0))
                    .horarioFin(LocalTime.of(16, 0))
                    .activo(true)
                    .build());

            System.out.println("Datos iniciales cargados: 3 especialidades, 3 médicos");
        }
    }
}
