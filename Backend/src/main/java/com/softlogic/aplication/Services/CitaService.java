package com.softlogic.aplication.Services;

import com.softlogic.domain.Irepository.IAuditoriaCitaRepository;
import com.softlogic.domain.Irepository.ICitaRepository;
import com.softlogic.domain.Irepository.IMedicoRepository;
import com.softlogic.domain.model.*;
import com.softlogic.infraestructure.db.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CitaService {

    private static final int DURACION_CITA_MINUTOS = 30;
    private static final int HORAS_ANTICIPACION_CANCELACION = 2;

    private final ICitaRepository citaRepository;
    private final IMedicoRepository medicoRepository;
    private final IAuditoriaCitaRepository auditoriaRepository;
    private final AuthService authService;

    @Transactional
    public Cita agendar(Long pacienteId, Long medicoId, LocalDateTime fechaInicio, String motivo) {
        LocalDateTime fechaFin = fechaInicio.plusMinutes(DURACION_CITA_MINUTOS);
        LocalDateTime ahora = LocalDateTime.now();

        // Validar que no sea en el pasado
        if (fechaInicio.isBefore(ahora)) {
            throw new IllegalStateException("No se puede agendar una cita en el pasado");
        }

        // Validar médico existe y está activo
        MedicoEntity medico = medicoRepository.findById(medicoId)
                .orElseThrow(() -> new IllegalArgumentException("Médico no encontrado"));

        if (!medico.getActivo()) {
            throw new IllegalStateException("El médico no está activo");
        }

        // Validar horario laboral
        LocalTime horaInicio = fechaInicio.toLocalTime();
        LocalTime horaFin = fechaFin.toLocalTime();

        if (horaInicio.isBefore(medico.getHorarioInicio()) || horaFin.isAfter(medico.getHorarioFin())) {
            throw new IllegalStateException(
                    "La cita debe estar dentro del horario laboral del médico: " +
                    medico.getHorarioInicio() + " - " + medico.getHorarioFin());
        }

        // Validar que no haya solapamiento con bloqueo pesimista
        List<Cita> solapadas = citaRepository.findCitasSolapadasConLock(medicoId, fechaInicio, fechaFin);
        if (!solapadas.isEmpty()) {
            throw new IllegalStateException("El médico ya tiene una cita en ese horario");
        }

        // Validar que el paciente no tenga otra cita con el mismo médico el mismo día
        List<Cita> citasPaciente = citaRepository.findCitasPacienteConMedicoEnFecha(
                pacienteId, medicoId, fechaInicio);
        if (!citasPaciente.isEmpty()) {
            throw new IllegalStateException("Ya tienes una cita con este médico en esta fecha");
        }

        // Crear la cita
        Cita cita = Cita.builder()
                .pacienteId(pacienteId)
                .medicoId(medicoId)
                .fechaInicio(fechaInicio)
                .fechaFin(fechaFin)
                .estado(EstadoCita.PROGRAMADA)
                .motivo(motivo)
                .build();

        Cita saved = citaRepository.save(cita);

        // Registrar auditoría
        registrarAuditoria(saved.getId(), null, EstadoCita.PROGRAMADA, pacienteId,
                "Cita agendada por el paciente");

        return saved;
    }

    @Transactional
    public Cita cambiarEstado(Long citaId, EstadoCita nuevoEstado, Long usuarioId, String comentario) {
        Cita cita = citaRepository.findById(citaId)
                .orElseThrow(() -> new IllegalArgumentException("Cita no encontrada"));

        EstadoCita estadoActual = cita.getEstado();

        // Validar que no sea un estado final
        if (estadoActual.esEstadoFinal()) {
            throw new IllegalStateException("La cita está en estado " + estadoActual + " y no se puede modificar");
        }

        // Validar transición
        if (!MaquinaEstadosCita.esTransicionValida(estadoActual, nuevoEstado)) {
            throw new IllegalStateException(
                    "No se puede cambiar de " + estadoActual + " a " + nuevoEstado);
        }

        // Validar regla de 2 horas de anticipación para cancelación
        if (nuevoEstado == EstadoCita.CANCELADA) {
            UsuarioEntity usuario = authService.findById(usuarioId)
                    .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

            if (usuario.getRol() == RolUsuario.PACIENTE) {
                LocalDateTime ahora = LocalDateTime.now();
                if (Duration.between(ahora, cita.getFechaInicio()).toHours() < HORAS_ANTICIPACION_CANCELACION) {
                    throw new IllegalStateException(
                            "Debe cancelar con al menos " + HORAS_ANTICIPACION_CANCELACION +
                            " horas de anticipación");
                }
            }
        }

        // Validar NO_SHOW solo después de la hora de la cita
        if (nuevoEstado == EstadoCita.NO_SHOW && LocalDateTime.now().isBefore(cita.getFechaInicio())) {
            throw new IllegalStateException("No se puede marcar como NO_SHOW antes de la hora de la cita");
        }

        cita.setEstado(nuevoEstado);
        Cita updated = citaRepository.save(cita);

        // Registrar auditoría
        registrarAuditoria(citaId, estadoActual, nuevoEstado, usuarioId, comentario);

        return updated;
    }

    @Transactional
    public Cita reagendar(Long citaId, LocalDateTime nuevaFechaInicio, Long usuarioId) {
        Cita cita = citaRepository.findById(citaId)
                .orElseThrow(() -> new IllegalArgumentException("Cita no encontrada"));

        EstadoCita estadoActual = cita.getEstado();

        // Validar que no sea estado final
        if (estadoActual.esEstadoFinal()) {
            throw new IllegalStateException("La cita está en estado " + estadoActual + " y no se puede reagendar");
        }

        // Validar anticipación de 2 horas
        LocalDateTime ahora = LocalDateTime.now();
        if (Duration.between(ahora, cita.getFechaInicio()).toHours() < HORAS_ANTICIPACION_CANCELACION) {
            throw new IllegalStateException(
                    "Debe reagendar con al menos " + HORAS_ANTICIPACION_CANCELACION +
                    " horas de anticipación");
        }

        // Validar que la nueva fecha no sea en el pasado
        if (nuevaFechaInicio.isBefore(ahora)) {
            throw new IllegalStateException("No se puede reagendar a una fecha en el pasado");
        }

        LocalDateTime nuevaFechaFin = nuevaFechaInicio.plusMinutes(DURACION_CITA_MINUTOS);

        // Validar horario laboral del médico
        MedicoEntity medico = medicoRepository.findById(cita.getMedicoId())
                .orElseThrow(() -> new IllegalArgumentException("Médico no encontrado"));

        LocalTime horaInicio = nuevaFechaInicio.toLocalTime();
        LocalTime horaFin = nuevaFechaFin.toLocalTime();

        if (horaInicio.isBefore(medico.getHorarioInicio()) || horaFin.isAfter(medico.getHorarioFin())) {
            throw new IllegalStateException(
                    "La nueva fecha debe estar dentro del horario laboral del médico");
        }

        // Validar solapamiento (excluyendo la cita actual)
        List<Cita> solapadas = citaRepository.findCitasSolapadasConLock(
                cita.getMedicoId(), nuevaFechaInicio, nuevaFechaFin);
        solapadas = solapadas.stream()
                .filter(c -> !c.getId().equals(citaId))
                .collect(Collectors.toList());

        if (!solapadas.isEmpty()) {
            throw new IllegalStateException("El médico ya tiene una cita en ese horario");
        }

        // Actualizar cita
        EstadoCita estadoAnterior = cita.getEstado();
        cita.setFechaInicio(nuevaFechaInicio);
        cita.setFechaFin(nuevaFechaFin);
        cita.setEstado(EstadoCita.PROGRAMADA);

        Cita updated = citaRepository.save(cita);

        // Registrar auditoría
        registrarAuditoria(citaId, estadoAnterior, EstadoCita.PROGRAMADA, usuarioId,
                "Cita reagendada a " + nuevaFechaInicio);

        return updated;
    }

    public List<Cita> listarMisCitas(Long pacienteId, EstadoCita estado, LocalDate fecha) {
        if (estado != null) {
            return citaRepository.findByPacienteIdAndEstadoNot(pacienteId, null)
                    .stream()
                    .filter(c -> c.getEstado() == estado)
                    .collect(Collectors.toList());
        }
        return citaRepository.findByPacienteIdAndEstadoNot(pacienteId, null);
    }

    public Optional<Cita> detalleCita(Long citaId) {
        return citaRepository.findById(citaId);
    }

    public List<AuditoriaCitaEntity> obtenerAuditoria(Long citaId) {
        return auditoriaRepository.findByCitaId(citaId);
    }

    public List<LocalDateTime> obtenerDisponibilidad(Long medicoId, LocalDate fecha) {
        MedicoEntity medico = medicoRepository.findById(medicoId)
                .orElseThrow(() -> new IllegalArgumentException("Médico no encontrado"));

        LocalTime inicio = medico.getHorarioInicio();
        LocalTime fin = medico.getHorarioFin();

        // Obtener citas ocupadas del día en una sola consulta
        List<Cita> citasOcupadas = citaRepository.findCitasSolapadas(
                medicoId,
                fecha.atTime(inicio),
                fecha.atTime(fin)
        );

        Set<LocalDateTime> slotsOcupados = citasOcupadas.stream()
                .flatMap(c -> {
                    Set<LocalDateTime> slots = new HashSet<>();
                    LocalDateTime slot = c.getFechaInicio();
                    while (slot.isBefore(c.getFechaFin())) {
                        slots.add(slot);
                        slot = slot.plusMinutes(DURACION_CITA_MINUTOS);
                    }
                    return slots.stream();
                })
                .collect(Collectors.toSet());

        // Generar slots disponibles
        List<LocalDateTime> slotsDisponibles = new ArrayList<>();
        LocalDateTime slotActual = fecha.atTime(inicio);

        while (!slotActual.toLocalTime().isAfter(fin.minusMinutes(DURACION_CITA_MINUTOS))) {
            if (!slotsOcupados.contains(slotActual) && slotActual.isAfter(LocalDateTime.now())) {
                slotsDisponibles.add(slotActual);
            }
            slotActual = slotActual.plusMinutes(DURACION_CITA_MINUTOS);
        }

        return slotsDisponibles;
    }

    private void registrarAuditoria(Long citaId, EstadoCita estadoAnterior,
                                     EstadoCita estadoNuevo, Long usuarioId, String comentario) {
        AuditoriaCitaEntity auditoria = AuditoriaCitaEntity.builder()
                .cita(CitaEntity.builder().id(citaId).build())
                .estadoAnterior(estadoAnterior)
                .estadoNuevo(estadoNuevo)
                .usuario(UsuarioEntity.builder().id(usuarioId).build())
                .comentario(comentario)
                .build();
        auditoriaRepository.save(auditoria);
    }
}
