import api from './api';
import type { LoginRequest, RegistroRequest, AuthResponse } from '../types';

export const authService = {
  async login(data: LoginRequest): Promise<AuthResponse> {
    const response = await api.post<AuthResponse>('/auth/login', data);
    return response.data;
  },

  async registro(data: RegistroRequest): Promise<AuthResponse> {
    const response = await api.post<AuthResponse>('/auth/registro', data);
    return response.data;
  },
};
