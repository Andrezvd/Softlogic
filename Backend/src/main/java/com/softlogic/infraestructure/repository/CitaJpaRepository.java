package com.softlogic.infraestructure.repository;

import com.softlogic.domain.model.EstadoCita;
import com.softlogic.infraestructure.db.CitaEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CitaJpaRepository extends JpaRepository<CitaEntity, Long> {

    List<CitaEntity> findByPacienteIdAndEstadoNotOrderByFechaInicioDesc(Long pacienteId, EstadoCita estado);

    List<CitaEntity> findByPacienteIdAndFechaInicioBetweenAndEstadoNot(
            Long pacienteId, LocalDateTime inicio, LocalDateTime fin, EstadoCita estado);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM CitaEntity c WHERE c.medico.id = :medicoId " +
           "AND c.fechaInicio < :fin AND c.fechaFin > :inicio " +
           "AND c.estado NOT IN ('CANCELADA', 'NO_SHOW')")
    List<CitaEntity> findCitasSolapadasConLock(
            @Param("medicoId") Long medicoId,
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin);

    @Query("SELECT c FROM CitaEntity c WHERE c.medico.id = :medicoId " +
           "AND c.fechaInicio < :fin AND c.fechaFin > :inicio " +
           "AND c.estado NOT IN ('CANCELADA', 'NO_SHOW')")
    List<CitaEntity> findCitasSolapadas(
            @Param("medicoId") Long medicoId,
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin);

    @Query("SELECT c FROM CitaEntity c WHERE c.paciente.id = :pacienteId " +
           "AND c.medico.id = :medicoId " +
           "AND FUNCTION('DATE', c.fechaInicio) = FUNCTION('DATE', :fecha) " +
           "AND c.estado NOT IN ('CANCELADA', 'NO_SHOW')")
    List<CitaEntity> findCitasPacienteConMedicoEnFecha(
            @Param("pacienteId") Long pacienteId,
            @Param("medicoId") Long medicoId,
            @Param("fecha") LocalDateTime fecha);

    Optional<CitaEntity> findByIdAndPacienteId(Long id, Long pacienteId);
}
