import { apiRequest } from './client';
import type { Source, SourceRequest } from '../types';

export const sourcesApi = {
  list: () => apiRequest<Source[]>('/sources'),
  create: (request: SourceRequest) =>
    apiRequest<Source>('/sources', { method: 'POST', body: request }),
};
