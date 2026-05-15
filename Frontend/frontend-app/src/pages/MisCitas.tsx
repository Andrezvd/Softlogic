import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { citaService } from '../services/citaService';
import type { Cita, CitaDetalle, CambioEstadoRequest, ReagendarRequest, Disponibilidad } from '../types';

export default function MisCitas() {
  const [citas, setCitas] = useState<Cita[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [selectedCita, setSelectedCita] = useState<CitaDetalle | null>(null);
  const [showDetail, setShowDetail] = useState(false);
  const [detailLoading, setDetailLoading] = useState(false);

  // Estados para acciones
  const [actionCitaId, setActionCitaId] = useState<number | null>(null);
  const [actionType, setActionType] = useState<'cancelar' | 'confirmar' | 'reagendar' | null>(null);
  const [comentario, setComentario] = useState('');
  const [nuevaFecha, setNuevaFecha] = useState('');
  const [nuevaHora, setNuevaHora] = useState('');
  const [disponibilidad, setDisponibilidad] = useState<Disponibilidad[]>([]);
  const [actionLoading, setActionLoading] = useState(false);
  const [actionError, setActionError] = useState('');
  const [actionSuccess, setActionSuccess] = useState('');

  useEffect(() => {
    loadCitas();
  }, []);

  const loadCitas = async () => {
    try {
      const data = await citaService.getMisCitas();
      setCitas(data);
    } catch (err: any) {
      setError('Error al cargar las citas');
    } finally {
      setLoading(false);
    }
  };

  const getEstadoBadge = (estado: string) => {
    const colors: Record<string, string> = {
      PENDIENTE: 'warning',
      CONFIRMADA: 'success',
      CANCELADA: 'danger',
      COMPLETADA: 'info',
      REAGENDADA: 'secondary',
    };
    return `badge bg-${colors[estado] || 'primary'}`;
  };

  const verDetalle = async (id: number) => {
    setDetailLoading(true);
    setActionError('');
    try {
      const data = await citaService.getCitaDetalle(id);
      setSelectedCita(data);
      setShowDetail(true);
    } catch (err: any) {
      setActionError('Error al cargar el detalle de la cita');
    } finally {
      setDetailLoading(false);
    }
  };

  const iniciarAccion = (citaId: number, tipo: 'cancelar' | 'confirmar' | 'reagendar') => {
    setActionCitaId(citaId);
    setActionType(tipo);
    setComentario('');
    setNuevaFecha('');
    setNuevaHora('');
    setDisponibilidad([]);
    setActionError('');
    setActionSuccess('');
  };

  const handleFechaChange = async (f: string) => {
    setNuevaFecha(f);
    setNuevaHora('');
    if (actionCitaId && f) {
      try {
        const cita = citas.find((c) => c.id === actionCitaId);
        if (cita) {
          const data = await citaService.getDisponibilidad(cita.medicoId, f);
          setDisponibilidad(data);
        }
      } catch {
        setActionError('Error al cargar disponibilidad');
      }
    }
  };

  const ejecutarAccion = async () => {
    if (!actionCitaId || !actionType) return;
    setActionLoading(true);
    setActionError('');
    setActionSuccess('');

    try {
      if (actionType === 'cancelar') {
        const data: CambioEstadoRequest = { nuevoEstado: 'CANCELADA', comentario };
        await citaService.cambiarEstado(actionCitaId, data);
        setActionSuccess('Cita cancelada exitosamente');
      } else if (actionType === 'confirmar') {
        const data: CambioEstadoRequest = { nuevoEstado: 'CONFIRMADA', comentario };
        await citaService.cambiarEstado(actionCitaId, data);
        setActionSuccess('Cita confirmada exitosamente');
      } else if (actionType === 'reagendar') {
        const data: ReagendarRequest = {
          nuevaFechaInicio: `${nuevaFecha}T${nuevaHora}:00`,
          motivo: comentario,
        };
        await citaService.reagendar(actionCitaId, data);
        setActionSuccess('Cita reagendada exitosamente');
      }

      // Recargar citas
      await loadCitas();
      setActionCitaId(null);
      setActionType(null);
    } catch (err: any) {
      setActionError(err.response?.data?.message || 'Error al ejecutar la acción');
    } finally {
      setActionLoading(false);
    }
  };

  const cerrarModal = () => {
    setShowDetail(false);
    setSelectedCita(null);
    setActionCitaId(null);
    setActionType(null);
    setActionError('');
    setActionSuccess('');
  };

  if (loading) {
    return (
      <div className="d-flex justify-content-center mt-5">
        <div className="spinner-border" role="status">
          <span className="visually-hidden">Cargando...</span>
        </div>
      </div>
    );
  }

  return (
    <div className="container">
      <div className="row mb-4">
        <div className="col-12">
          <h2>Mis Citas</h2>
          <Link to="/agendar" className="btn btn-primary">
            ➕ Agendar Nueva Cita
          </Link>
        </div>
      </div>

      {error && <div className="alert alert-danger">{error}</div>}

      {citas.length === 0 ? (
        <div className="card">
          <div className="card-body text-center py-5">
            <p className="text-muted mb-3">
              No tienes citas registradas.
            </p>
            <Link to="/agendar" className="btn btn-primary">
              Agendar mi primera cita
            </Link>
          </div>
        </div>
      ) : (
        <div className="table-responsive">
          <table className="table table-hover">
            <thead className="table-light">
              <tr>
                <th>#</th>
                <th>Médico</th>
                <th>Especialidad</th>
                <th>Fecha y Hora</th>
                <th>Estado</th>
                <th>Motivo</th>
                <th>Acciones</th>
              </tr>
            </thead>
            <tbody>
              {citas.map((cita, index) => (
                <tr key={cita.id}>
                  <td>{index + 1}</td>
                  <td>{cita.medicoNombre}</td>
                  <td>{cita.especialidadNombre}</td>
                  <td>{new Date(cita.fechaInicio).toLocaleString()}</td>
                  <td>
                    <span className={getEstadoBadge(cita.estado)}>
                      {cita.estado}
                    </span>
                  </td>
                  <td>
                    <span className="text-truncate d-inline-block" style={{ maxWidth: '150px' }}>
                      {cita.motivo}
                    </span>
                  </td>
                  <td>
                    <div className="btn-group btn-group-sm">
                      <button
                        className="btn btn-outline-primary"
                        onClick={() => verDetalle(cita.id)}
                        disabled={detailLoading}
                      >
                        Detalle
                      </button>
                      {(cita.estado === 'PENDIENTE') && (
                        <>
                          <button
                            className="btn btn-outline-success"
                            onClick={() => iniciarAccion(cita.id, 'confirmar')}
                          >
                            Confirmar
                          </button>
                          <button
                            className="btn btn-outline-danger"
                            onClick={() => iniciarAccion(cita.id, 'cancelar')}
                          >
                            Cancelar
                          </button>
                        </>
                      )}
                      {(cita.estado === 'PENDIENTE' || cita.estado === 'CONFIRMADA') && (
                        <button
                          className="btn btn-outline-secondary"
                          onClick={() => iniciarAccion(cita.id, 'reagendar')}
                        >
                          Reagendar
                        </button>
                      )}
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {/* Modal de Detalle */}
      {showDetail && selectedCita && (
        <div className="modal d-block" tabIndex={-1} style={{ backgroundColor: 'rgba(0,0,0,0.5)' }}>
          <div className="modal-dialog modal-lg">
            <div className="modal-content">
              <div className="modal-header">
                <h5 className="modal-title">Detalle de Cita #{selectedCita.id}</h5>
                <button type="button" className="btn-close" onClick={cerrarModal}></button>
              </div>
              <div className="modal-body">
                <div className="row mb-3">
                  <div className="col-md-6">
                    <strong>Médico:</strong> {selectedCita.medicoNombre}
                  </div>
                  <div className="col-md-6">
                    <strong>Especialidad:</strong> {selectedCita.especialidadNombre}
                  </div>
                </div>
                <div className="row mb-3">
                  <div className="col-md-6">
                    <strong>Fecha Inicio:</strong>{' '}
                    {new Date(selectedCita.fechaInicio).toLocaleString()}
                  </div>
                  <div className="col-md-6">
                    <strong>Fecha Fin:</strong>{' '}
                    {new Date(selectedCita.fechaFin).toLocaleString()}
                  </div>
                </div>
                <div className="mb-3">
                  <strong>Estado:</strong>{' '}
                  <span className={getEstadoBadge(selectedCita.estado)}>
                    {selectedCita.estado}
                  </span>
                </div>
                <div className="mb-3">
                  <strong>Motivo:</strong>
                  <p className="mb-0">{selectedCita.motivo}</p>
                </div>

                {/* Auditoría */}
                {selectedCita.auditoria && selectedCita.auditoria.length > 0 && (
                  <div className="mt-4">
                    <h6>Historial de Cambios</h6>
                    <table className="table table-sm">
                      <thead>
                        <tr>
                          <th>Fecha</th>
                          <th>Usuario</th>
                          <th>Estado Anterior</th>
                          <th>Estado Nuevo</th>
                          <th>Comentario</th>
                        </tr>
                      </thead>
                      <tbody>
                        {selectedCita.auditoria.map((aud) => (
                          <tr key={aud.id}>
                            <td>{new Date(aud.fecha).toLocaleString()}</td>
                            <td>{aud.usuarioNombre}</td>
                            <td>{aud.estadoAnterior}</td>
                            <td>
                              <span className={getEstadoBadge(aud.estadoNuevo)}>
                                {aud.estadoNuevo}
                              </span>
                            </td>
                            <td>{aud.comentario || '-'}</td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </div>
              <div className="modal-footer">
                <button type="button" className="btn btn-secondary" onClick={cerrarModal}>
                  Cerrar
                </button>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Modal de Acción */}
      {actionCitaId && actionType && (
        <div className="modal d-block" tabIndex={-1} style={{ backgroundColor: 'rgba(0,0,0,0.5)' }}>
          <div className="modal-dialog">
            <div className="modal-content">
              <div className="modal-header">
                <h5 className="modal-title">
                  {actionType === 'cancelar' && 'Cancelar Cita'}
                  {actionType === 'confirmar' && 'Confirmar Cita'}
                  {actionType === 'reagendar' && 'Reagendar Cita'}
                </h5>
                <button type="button" className="btn-close" onClick={cerrarModal}></button>
              </div>
              <div className="modal-body">
                {actionError && (
                  <div className="alert alert-danger">{actionError}</div>
                )}
                {actionSuccess && (
                  <div className="alert alert-success">{actionSuccess}</div>
                )}

                {actionType === 'reagendar' && (
                  <>
                    <div className="mb-3">
                      <label className="form-label">Nueva Fecha</label>
                      <input
                        type="date"
                        className="form-control"
                        value={nuevaFecha}
                        onChange={(e) => handleFechaChange(e.target.value)}
                        min={new Date().toISOString().split('T')[0]}
                      />
                    </div>
                    <div className="mb-3">
                      <label className="form-label">Nueva Hora</label>
                      <select
                        className="form-select"
                        value={nuevaHora}
                        onChange={(e) => setNuevaHora(e.target.value)}
                        disabled={!nuevaFecha}
                      >
                        <option value="">Seleccione una hora</option>
                        {disponibilidad
                          .filter((d) => d.disponible)
                          .map((d) => (
                            <option key={d.hora} value={d.hora}>
                              {d.hora}
                            </option>
                          ))}
                      </select>
                    </div>
                  </>
                )}

                <div className="mb-3">
                  <label className="form-label">
                    {actionType === 'reagendar' ? 'Motivo del cambio' : 'Comentario (opcional)'}
                  </label>
                  <textarea
                    className="form-control"
                    rows={3}
                    value={comentario}
                    onChange={(e) => setComentario(e.target.value)}
                    placeholder={
                      actionType === 'cancelar'
                        ? '¿Por qué deseas cancelar?'
                        : actionType === 'confirmar'
                        ? 'Comentario adicional'
                        : 'Motivo del reagendamiento'
                    }
                  />
                </div>
              </div>
              <div className="modal-footer">
                <button type="button" className="btn btn-secondary" onClick={cerrarModal}>
                  Cerrar
                </button>
                {!actionSuccess && (
                  <button
                    type="button"
                    className={`btn ${
                      actionType === 'cancelar'
                        ? 'btn-danger'
                        : actionType === 'confirmar'
                        ? 'btn-success'
                        : 'btn-primary'
                    }`}
                    onClick={ejecutarAccion}
                    disabled={
                      actionLoading ||
                      (actionType === 'reagendar' && (!nuevaFecha || !nuevaHora))
                    }
                  >
                    {actionLoading
                      ? 'Procesando...'
                      : actionType === 'cancelar'
                      ? 'Sí, cancelar'
                      : actionType === 'confirmar'
                      ? 'Sí, confirmar'
                      : 'Reagendar'}
                  </button>
                )}
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
