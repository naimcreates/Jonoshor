import { apiRequest } from './client';
import type { AuthResponse, User } from '../types';

export const authApi = {
  register: (name: string, email: string, password: string) =>
    apiRequest<AuthResponse>('/auth/register', {
      method: 'POST',
      body: { name, email, password },
      skipAuthRedirect: true,
    }),
  login: (email: string, password: string) =>
    apiRequest<AuthResponse>('/auth/login', {
      method: 'POST',
      body: { email, password },
      skipAuthRedirect: true,
    }),
  me: () => apiRequest<User>('/auth/me'),
};
