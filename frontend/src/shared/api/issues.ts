import { apiRequest, queryString } from './client';
import type { Issue, IssueRequest, PageResponse, TimelineEntry } from '../types';

export interface IssueFilters {
  keyword?: string;
  district?: string;
  status?: string;
  type?: string;
  sort?: string;
  page?: number;
  size?: number;
}

export const issuesApi = {
  list: (filters: IssueFilters) =>
    apiRequest<PageResponse<Issue>>(`/issues${queryString({ ...filters })}`),
  get: (id: number | string) => apiRequest<Issue>(`/issues/${id}`),
  create: (request: IssueRequest) =>
    apiRequest<Issue>('/issues', { method: 'POST', body: request }),
  update: (id: number, request: IssueRequest) =>
    apiRequest<Issue>(`/issues/${id}`, { method: 'PUT', body: request }),
  remove: (id: number) => apiRequest<void>(`/issues/${id}`, { method: 'DELETE' }),
  my: () => apiRequest<Issue[]>('/issues/my'),
  timeline: (id: number | string) => apiRequest<TimelineEntry[]>(`/issues/${id}/timeline`),
  addTimeline: (id: number | string, title: string, details: string, sourceLink?: string) =>
    apiRequest<TimelineEntry>(`/issues/${id}/timeline`, {
      method: 'POST',
      body: { title, details, sourceLink: sourceLink || undefined },
    }),
};
