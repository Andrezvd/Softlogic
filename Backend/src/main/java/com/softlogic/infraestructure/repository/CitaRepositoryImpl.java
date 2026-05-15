package com.softlogic.infraestructure.repository;

import com.softlogic.domain.Irepository.ICitaRepository;
import com.softlogic.domain.model.Cita;
import com.softlogic.domain.model.EstadoCita;
import com.softlogic.infraestructure.db.CitaEntity;
import com.softlogic.infraestructure.mappers.CitaMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class CitaRepositoryImpl implements ICitaRepository {

    private final CitaJpaRepository jpaRepository;
    private final CitaMapper mapper;

    @Override
    @Transactional
    public Cita save(Cita cita) {
        CitaEntity entity = mapper.toEntity(cita);
        CitaEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Cita> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Cita> findByIdAndPacienteId(Long id, Long pacienteId) {
        return jpaRepository.findByIdAndPacienteId(id, pacienteId).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Cita> findByPacienteIdAndEstadoNot(Long pacienteId, EstadoCita estado) {
        return jpaRepository.findByPacienteIdAndEstadoNotOrderByFechaInicioDesc(pacienteId, estado)
                .stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Cita> findCitasSolapadas(Long medicoId, LocalDateTime inicio, LocalDateTime fin) {
        return jpaRepository.findCitasSolapadas(medicoId, inicio, fin)
                .stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public List<Cita> findCitasSolapadasConLock(Long medicoId, LocalDateTime inicio, LocalDateTime fin) {
        return jpaRepository.findCitasSolapadasConLock(medicoId, inicio, fin)
                .stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Cita> findCitasPacienteConMedicoEnFecha(Long pacienteId, Long medicoId, LocalDateTime fecha) {
        return jpaRepository.findCitasPacienteConMedicoEnFecha(pacienteId, medicoId, fecha)
                .stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }
}
