import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { citaService } from '../services/citaService';
import type { Especialidad, Medico, Disponibilidad } from '../types';

export default function AgendarCita() {
  const navigate = useNavigate();
  const [especialidades, setEspecialidades] = useState<Especialidad[]>([]);
  const [medicos, setMedicos] = useState<Medico[]>([]);
  const [disponibilidad, setDisponibilidad] = useState<Disponibilidad[]>([]);
  const [especialidadId, setEspecialidadId] = useState('');
  const [medicoId, setMedicoId] = useState('');
  const [fecha, setFecha] = useState('');
  const [hora, setHora] = useState('');
  const [motivo, setMotivo] = useState('');
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [loading, setLoading] = useState(false);
  const [loadingMedicos, setLoadingMedicos] = useState(false);
  const [loadingDisponibilidad, setLoadingDisponibilidad] = useState(false);

  useEffect(() => {
    loadEspecialidades();
  }, []);

  const loadEspecialidades = async () => {
    try {
      const data = await citaService.getEspecialidades();
      setEspecialidades(data);
    } catch (err: any) {
      setError('Error al cargar especialidades');
    }
  };

  const handleEspecialidadChange = async (id: string) => {
    setEspecialidadId(id);
    setMedicoId('');
    setDisponibilidad([]);
    setHora('');
    if (id) {
      setLoadingMedicos(true);
      try {
        const data = await citaService.getMedicos(Number(id));
        setMedicos(data.filter((m) => m.activo));
      } catch (err: any) {
        setError('Error al cargar médicos');
      } finally {
        setLoadingMedicos(false);
      }
    } else {
      setMedicos([]);
    }
  };

  const handleMedicoChange = async (id: string) => {
    setMedicoId(id);
    setDisponibilidad([]);
    setHora('');
  };

  const handleFechaChange = async (f: string) => {
    setFecha(f);
    setHora('');
    if (medicoId && f) {
      setLoadingDisponibilidad(true);
      try {
        const data = await citaService.getDisponibilidad(Number(medicoId), f);
        setDisponibilidad(data);
      } catch (err: any) {
        setError('Error al cargar disponibilidad');
      } finally {
        setLoadingDisponibilidad(false);
      }
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setSuccess('');
    setLoading(true);

    try {
      const fechaInicio = `${fecha}T${hora}:00`;
      await citaService.agendarCita({
        medicoId: Number(medicoId),
        fechaInicio,
        motivo,
      });
      setSuccess('Cita agendada exitosamente');
      setTimeout(() => navigate('/mis-citas'), 2000);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Error al agendar la cita');
    } finally {
      setLoading(false);
    }
  };

  // Obtener la fecha mínima (hoy) y máxima (30 días)
  const today = new Date().toISOString().split('T')[0];
  const maxDate = new Date(Date.now() + 30 * 24 * 60 * 60 * 1000).toISOString().split('T')[0];

  return (
    <div className="container">
      <div className="row justify-content-center">
        <div className="col-md-8 col-lg-6">
          <div className="card shadow">
            <div className="card-body p-4">
              <h2 className="text-center mb-4">Agendar Nueva Cita</h2>

              {error && (
                <div className="alert alert-danger" role="alert">
                  {error}
                </div>
              )}
              {success && (
                <div className="alert alert-success" role="alert">
                  {success}
                </div>
              )}

              <form onSubmit={handleSubmit}>
                {/* Especialidad */}
                <div className="mb-3">
                  <label htmlFor="especialidad" className="form-label">
                    Especialidad
                  </label>
                  <select
                    className="form-select"
                    id="especialidad"
                    value={especialidadId}
                    onChange={(e) => handleEspecialidadChange(e.target.value)}
                    required
                  >
                    <option value="">Seleccione una especialidad</option>
                    {especialidades.map((esp) => (
                      <option key={esp.id} value={esp.id}>
                        {esp.nombre}
                      </option>
                    ))}
                  </select>
                </div>

                {/* Médico */}
                <div className="mb-3">
                  <label htmlFor="medico" className="form-label">
                    Médico
                  </label>
                  <select
                    className="form-select"
                    id="medico"
                    value={medicoId}
                    onChange={(e) => handleMedicoChange(e.target.value)}
                    required
                    disabled={!especialidadId || loadingMedicos}
                  >
                    <option value="">
                      {loadingMedicos
                        ? 'Cargando médicos...'
                        : 'Seleccione un médico'}
                    </option>
                    {medicos.map((med) => (
                      <option key={med.id} value={med.id}>
                        {med.nombre} ({med.horarioInicio} - {med.horarioFin})
                      </option>
                    ))}
                  </select>
                </div>

                {/* Fecha */}
                <div className="mb-3">
                  <label htmlFor="fecha" className="form-label">
                    Fecha
                  </label>
                  <input
                    type="date"
                    className="form-control"
                    id="fecha"
                    value={fecha}
                    onChange={(e) => handleFechaChange(e.target.value)}
                    min={today}
                    max={maxDate}
                    required
                    disabled={!medicoId}
                  />
                </div>

                {/* Hora */}
                <div className="mb-3">
                  <label htmlFor="hora" className="form-label">
                    Hora
                  </label>
                  <select
                    className="form-select"
                    id="hora"
                    value={hora}
                    onChange={(e) => setHora(e.target.value)}
                    required
                    disabled={!fecha || loadingDisponibilidad}
                  >
                    <option value="">
                      {loadingDisponibilidad
                        ? 'Cargando disponibilidad...'
                        : disponibilidad.length === 0 && fecha
                        ? 'Sin horarios disponibles'
                        : 'Seleccione una hora'}
                    </option>
                    {disponibilidad
                      .filter((d) => d.disponible)
                      .map((d) => (
                        <option key={d.hora} value={d.hora}>
                          {d.hora}
                        </option>
                      ))}
                  </select>
                </div>

                {/* Motivo */}
                <div className="mb-3">
                  <label htmlFor="motivo" className="form-label">
                    Motivo de la consulta
                  </label>
                  <textarea
                    className="form-control"
                    id="motivo"
                    rows={3}
                    value={motivo}
                    onChange={(e) => setMotivo(e.target.value)}
                    required
                    placeholder="Describa brevemente el motivo de su consulta"
                  />
                </div>

                <button
                  type="submit"
                  className="btn btn-primary w-100"
                  disabled={loading}
                >
                  {loading ? 'Agendando...' : 'Agendar Cita'}
                </button>
              </form>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
