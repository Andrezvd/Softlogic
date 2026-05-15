import api from './api';
import type {
  Especialidad,
  Medico,
  Disponibilidad,
  AgendarCitaRequest,
  Cita,
  CitaDetalle,
  CambioEstadoRequest,
  ReagendarRequest,
} from '../types';

export const citaService = {
  // Especialidades
  async getEspecialidades(): Promise<Especialidad[]> {
    const response = await api.get<Especialidad[]>('/especialidades');
    return response.data;
  },

  // Médicos
  async getMedicos(especialidadId?: number): Promise<Medico[]> {
    const params = especialidadId ? { especialidadId } : {};
    const response = await api.get<Medico[]>('/medicos', { params });
    return response.data;
  },

  // Disponibilidad
  async getDisponibilidad(medicoId: number, fecha: string): Promise<Disponibilidad[]> {
    const response = await api.get<Disponibilidad[]>(
      `/medicos/${medicoId}/disponibilidad`,
      { params: { fecha } }
    );
    return response.data;
  },

  // Agendar cita
  async agendarCita(data: AgendarCitaRequest): Promise<Cita> {
    const response = await api.post<Cita>('/citas', data);
    return response.data;
  },

  // Mis citas
  async getMisCitas(): Promise<Cita[]> {
    const response = await api.get<Cita[]>('/citas');
    return response.data;
  },

  // Detalle de cita
  async getCitaDetalle(id: number): Promise<CitaDetalle> {
    const response = await api.get<CitaDetalle>(`/citas/${id}`);
    return response.data;
  },

  // Cambiar estado
  async cambiarEstado(id: number, data: CambioEstadoRequest): Promise<Cita> {
    const response = await api.patch<Cita>(`/citas/${id}/estado`, data);
    return response.data;
  },

  // Reagendar
  async reagendar(id: number, data: ReagendarRequest): Promise<Cita> {
    const response = await api.put<Cita>(`/citas/${id}/reagendar`, data);
    return response.data;
  },
};
