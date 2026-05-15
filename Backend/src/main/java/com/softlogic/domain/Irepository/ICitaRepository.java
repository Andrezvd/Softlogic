package com.softlogic.domain.Irepository;

import com.softlogic.domain.model.Cita;
import com.softlogic.domain.model.EstadoCita;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ICitaRepository {
    Cita save(Cita cita);
    Optional<Cita> findById(Long id);
    Optional<Cita> findByIdAndPacienteId(Long id, Long pacienteId);
    List<Cita> findByPacienteIdAndEstadoNot(Long pacienteId, EstadoCita estado);
    List<Cita> findCitasSolapadas(Long medicoId, LocalDateTime inicio, LocalDateTime fin);
    List<Cita> findCitasSolapadasConLock(Long medicoId, LocalDateTime inicio, LocalDateTime fin);
    List<Cita> findCitasPacienteConMedicoEnFecha(Long pacienteId, Long medicoId, LocalDateTime fecha);
}
