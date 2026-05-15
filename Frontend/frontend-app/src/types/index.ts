export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegistroRequest {
  nombre: string;
  documento: string;
  email: string;
  password: string;
}

export interface AuthResponse {
  token: string;
  email: string;
  nombre: string;
  rol: string;
}

export interface Especialidad {
  id: number;
  nombre: string;
  descripcion: string;
}

export interface Medico {
  id: number;
  nombre: string;
  especialidadId: number;
  especialidadNombre: string;
  horarioInicio: string;
  horarioFin: string;
  activo: boolean;
}

export interface Disponibilidad {
  hora: string;
  disponible: boolean;
}

export interface AgendarCitaRequest {
  medicoId: number;
  fechaInicio: string;
  motivo: string;
}

export interface Cita {
  id: number;
  pacienteId: number;
  pacienteNombre: string;
  medicoId: number;
  medicoNombre: string;
  especialidadNombre: string;
  fechaInicio: string;
  fechaFin: string;
  estado: string;
  motivo: string;
  createdAt: string;
  updatedAt: string;
}

export interface AuditoriaEntry {
  id: number;
  citaId: number;
  usuarioId: number;
  usuarioNombre: string;
  estadoAnterior: string;
  estadoNuevo: string;
  fecha: string;
  comentario: string;
}

export interface CitaDetalle extends Cita {
  auditoria: AuditoriaEntry[];
}

export interface CambioEstadoRequest {
  nuevoEstado: string;
  comentario?: string;
}

export interface ReagendarRequest {
  nuevaFechaInicio: string;
  motivo?: string;
}
