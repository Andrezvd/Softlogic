import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { citaService } from '../services/citaService';
import type { Cita } from '../types';

export default function Dashboard() {
  const { user } = useAuth();
  const [citas, setCitas] = useState<Cita[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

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

  const citasPendientes = citas.filter((c) => c.estado === 'PENDIENTE' || c.estado === 'CONFIRMADA');
  const citasRecientes = citas.slice(0, 5);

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
          <h2>Bienvenido, {user?.nombre}</h2>
          <p className="text-muted">Panel de control de citas médicas</p>
        </div>
      </div>

      {/* Tarjetas de resumen */}
      <div className="row mb-4">
        <div className="col-md-4 mb-3">
          <div className="card text-white bg-primary">
            <div className="card-body">
              <h5 className="card-title">Total Citas</h5>
              <p className="card-text display-6">{citas.length}</p>
            </div>
          </div>
        </div>
        <div className="col-md-4 mb-3">
          <div className="card text-white bg-warning">
            <div className="card-body">
              <h5 className="card-title">Pendientes / Confirmadas</h5>
              <p className="card-text display-6">{citasPendientes.length}</p>
            </div>
          </div>
        </div>
        <div className="col-md-4 mb-3">
          <div className="card text-white bg-success">
            <div className="card-body">
              <h5 className="card-title">Completadas</h5>
              <p className="card-text display-6">
                {citas.filter((c) => c.estado === 'COMPLETADA').length}
              </p>
            </div>
          </div>
        </div>
      </div>

      {/* Acciones rápidas */}
      <div className="row mb-4">
        <div className="col-12">
          <div className="d-flex gap-2">
            <Link to="/agendar" className="btn btn-primary">
              ➕ Agendar Nueva Cita
            </Link>
            <Link to="/mis-citas" className="btn btn-outline-primary">
              📋 Ver Todas Mis Citas
            </Link>
          </div>
        </div>
      </div>

      {/* Citas recientes */}
      <div className="row">
        <div className="col-12">
          <div className="card">
            <div className="card-header">
              <h5 className="mb-0">Citas Recientes</h5>
            </div>
            <div className="card-body">
              {error && <div className="alert alert-danger">{error}</div>}
              {citasRecientes.length === 0 ? (
                <p className="text-muted mb-0">
                  No tienes citas registradas.{' '}
                  <Link to="/agendar">Agenda tu primera cita</Link>
                </p>
              ) : (
                <div className="table-responsive">
                  <table className="table table-hover">
                    <thead>
                      <tr>
                        <th>Médico</th>
                        <th>Especialidad</th>
                        <th>Fecha</th>
                        <th>Estado</th>
                        <th>Acción</th>
                      </tr>
                    </thead>
                    <tbody>
                      {citasRecientes.map((cita) => (
                        <tr key={cita.id}>
                          <td>{cita.medicoNombre}</td>
                          <td>{cita.especialidadNombre}</td>
                          <td>{new Date(cita.fechaInicio).toLocaleString()}</td>
                          <td>
                            <span className={getEstadoBadge(cita.estado)}>
                              {cita.estado}
                            </span>
                          </td>
                          <td>
                            <Link
                              to={`/mis-citas`}
                              className="btn btn-sm btn-outline-primary"
                            >
                              Ver
                            </Link>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
