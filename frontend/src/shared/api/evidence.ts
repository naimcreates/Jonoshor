import { apiRequest, queryString } from './client';
import type { Evidence } from '../types';

export const evidenceApi = {
  list: (params: { claimId?: number | string; issueId?: number | string }) =>
    apiRequest<Evidence[]>(`/evidence${queryString(params)}`),
  upload: (file: File, params: { claimId?: number; issueId?: number; description?: string }) => {
    const form = new FormData();
    form.append('file', file);
    if (params.claimId !== undefined) form.append('claimId', String(params.claimId));
    if (params.issueId !== undefined) form.append('issueId', String(params.issueId));
    if (params.description) form.append('description', params.description);
    return apiRequest<Evidence>('/evidence', { method: 'POST', formData: form });
  },
  remove: (id: number) => apiRequest<void>(`/evidence/${id}`, { method: 'DELETE' }),
  downloadUrl: (id: number) => `/api/evidence/${id}/download`,
};
