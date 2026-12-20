import { apiRequest } from './client';
import type { DistrictOption, MetaOption } from '../types';

export const metaApi = {
  districts: () => apiRequest<DistrictOption[]>('/meta/districts'),
  issueTypes: () => apiRequest<MetaOption[]>('/meta/issue-types'),
};
