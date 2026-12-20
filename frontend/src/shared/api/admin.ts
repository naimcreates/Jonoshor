import { apiRequest } from './client';
import type { AdminStats, Issue } from '../types';

export const adminApi = {
  pendingIssues: () => apiRequest<Issue[]>('/admin/issues/pending'),
  approve: (id: number) => apiRequest<Issue>(`/admin/issues/${id}/approve`, { method: 'PUT' }),
  reject: (id: number, reason: string) =>
    apiRequest<Issue>(`/admin/issues/${id}/reject`, { method: 'PUT', body: { reason } }),
  updateStatus: (id: number, status: string, note?: string) =>
    apiRequest<Issue>(`/admin/issues/${id}/status`, {
      method: 'PUT',
      body: { status, note: note || undefined },
    }),
  stats: () => apiRequest<AdminStats>('/admin/stats'),
};
