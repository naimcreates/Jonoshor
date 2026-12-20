import { apiRequest, queryString } from './client';
import type {
  Claim,
  ClaimRequest,
  CorrectionEntry,
  PageResponse,
  VerificationRecord,
  VerdictRequest,
} from '../types';

export interface ClaimFilters {
  status?: string;
  keyword?: string;
  issueId?: number;
  page?: number;
  size?: number;
}

export const claimsApi = {
  list: (filters: ClaimFilters) =>
    apiRequest<PageResponse<Claim>>(`/claims${queryString({ ...filters })}`),
  get: (id: number | string) => apiRequest<Claim>(`/claims/${id}`),
  create: (request: ClaimRequest) =>
    apiRequest<Claim>('/claims', { method: 'POST', body: request }),
  update: (id: number, request: ClaimRequest) =>
    apiRequest<Claim>(`/claims/${id}`, { method: 'PUT', body: request }),
  my: () => apiRequest<Claim[]>('/claims/my'),
  verifications: (id: number | string) =>
    apiRequest<VerificationRecord[]>(`/claims/${id}/verifications`),
  corrections: (id: number | string) =>
    apiRequest<CorrectionEntry[]>(`/claims/${id}/corrections`),
};

/** Verifier workflow endpoints (VERIFIER / ADMIN). */
export const verifierApi = {
  queue: (page = 0, size = 10) =>
    apiRequest<PageResponse<Claim>>(`/verifier/claims/queue${queryString({ page, size })}`),
  startReview: (id: number) =>
    apiRequest<Claim>(`/verifier/claims/${id}/start-review`, { method: 'PUT' }),
  verdict: (id: number, request: VerdictRequest) =>
    apiRequest<VerificationRecord>(`/verifier/claims/${id}/verdict`, {
      method: 'PUT',
      body: request,
    }),
};
