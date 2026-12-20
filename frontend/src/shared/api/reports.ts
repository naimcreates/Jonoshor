import { apiRequest, queryString } from './client';
import type { Report, ReportAction, ReportTargetType } from '../types';

export const reportsApi = {
  create: (targetType: ReportTargetType, targetId: number, reason: string) =>
    apiRequest<Report>('/reports', { method: 'POST', body: { targetType, targetId, reason } }),
  adminList: (status?: string) =>
    apiRequest<Report[]>(`/admin/reports${queryString({ status })}`),
  resolve: (id: number, action: ReportAction, note?: string) =>
    apiRequest<Report>(`/admin/reports/${id}/resolve`, {
      method: 'PUT',
      body: { action, note: note || undefined },
    }),
};
