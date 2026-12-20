/**
 * Shared API types. Field names mirror the backend DTOs exactly.
 * Phase 1 types come from the existing Java DTOs; Phase 2 types follow
 * BUILD-CONTRACT.md. Teammates: add your feature's types here (or in your
 * feature folder) following the same pattern.
 */

export type Role = 'CITIZEN' | 'VERIFIER' | 'OFFICIAL' | 'ADMIN';

export interface User {
  id: number;
  name: string;
  email: string;
  role: Role;
  createdAt?: string;
}

export interface AuthResponse {
  token: string;
  name: string;
  email: string;
  role: Role;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

/* ---------------- Issues (Phase 1) ---------------- */

export type IssueType = 'CORRUPTION' | 'CRIME' | 'FAKE_NEWS' | 'PUBLIC_SERVICE';

export type IssueStatus =
  | 'PENDING_APPROVAL'
  | 'REJECTED'
  | 'REPORTED'
  | 'UNDER_INVESTIGATION'
  | 'IN_COURT'
  | 'RESOLVED'
  | 'STALLED';

export interface Issue {
  id: number;
  type: string;
  issueType?: string;
  categoryName?: string;
  title: string;
  description: string;
  status: IssueStatus;
  district: string;
  sourceLink?: string | null;
  rejectionReason?: string | null;
  createdAt: string;
  updatedAt?: string;
  daysUnresolved: number;
  publiclyVisible: boolean;
  severity: number;
  submittedById: number;
  submittedByName: string;
  estimatedAmountBdt?: number | null;
  accusedOrganization?: string | null;
  crimeType?: string | null;
  policeCaseNumber?: string | null;
  claimText?: string | null;
  spreadPlatform?: string | null;
  affectedAuthority?: string | null;
  affectedPeopleCount?: number | null;
  hidden?: boolean;
}

export interface IssueRequest {
  type: string;
  title: string;
  description: string;
  district: string;
  sourceLink?: string;
  estimatedAmountBdt?: number;
  accusedOrganization?: string;
  crimeType?: string;
  policeCaseNumber?: string;
  claimText?: string;
  spreadPlatform?: string;
  affectedAuthority?: string;
  affectedPeopleCount?: number;
}

export interface TimelineEntry {
  id: number;
  issueId: number;
  entryDate: string;
  title: string;
  details: string;
  sourceLink?: string | null;
  addedById?: number | null;
  addedByName?: string | null;
  createdAt: string;
  systemGenerated: boolean;
  systemKey?: string | null;
}

export interface DistrictOption {
  value: string;
  bn: string;
  en: string;
}

export interface MetaOption {
  value: string;
  label: string;
}

export interface AdminStats {
  countsByStatus: Record<string, number>;
  countsByType: Record<string, number>;
}

/* ---------------- Claims & verification (Phase 2) ---------------- */

export type ClaimStatus = 'UNVERIFIED' | 'UNDER_REVIEW' | 'VERIFIED' | 'FALSE' | 'MISLEADING';
export type Verdict = 'VERIFIED' | 'FALSE' | 'MISLEADING';
export type VerificationLevel = 'COMMUNITY' | 'EXPERT' | 'OFFICIAL';

export interface Claim {
  id: number;
  title: string;
  statement: string;
  sourceLink?: string | null;
  issueId?: number | null;
  issueTitle?: string | null;
  submittedById: number;
  submittedByName: string;
  status: ClaimStatus;
  hidden?: boolean;
  createdAt: string;
  updatedAt?: string;
}

export interface ClaimRequest {
  title: string;
  statement: string;
  sourceLink?: string;
  issueId?: number;
}

export interface VerificationRecord {
  id: number;
  claimId: number;
  verifierId?: number;
  verifierName: string;
  verdict: Verdict;
  level: VerificationLevel;
  rationale: string;
  sourceLinks: string[];
  createdAt: string;
}

export interface VerdictRequest {
  verdict: Verdict;
  level: VerificationLevel;
  rationale: string;
  sourceLinks: string[];
}

export interface CorrectionEntry {
  id: number;
  claimId: number;
  actorId?: number;
  actorName: string;
  action: string;
  oldValue?: string | null;
  newValue?: string | null;
  note?: string | null;
  createdAt: string;
}

/* ---------------- Evidence (Phase 2) ---------------- */

export interface Evidence {
  id: number;
  fileName: string;
  contentType: string;
  sizeBytes: number;
  description?: string | null;
  claimId?: number | null;
  issueId?: number | null;
  uploadedById?: number;
  uploadedByName: string;
  createdAt: string;
}

/* ---------------- Sources (Phase 2) ---------------- */

export type SourceType = 'NEWS' | 'GOVERNMENT' | 'SOCIAL' | 'OTHER';

export interface Source {
  id: number;
  name: string;
  url: string;
  type: SourceType;
  reliabilityScore: number;
  createdById?: number;
  createdByName?: string;
  createdAt?: string;
}

export interface SourceRequest {
  name: string;
  url: string;
  type: SourceType;
}

/* ---------------- Reports / moderation (Phase 2) ---------------- */

export type ReportTargetType = 'ISSUE' | 'CLAIM';
export type ReportStatus = 'OPEN' | 'RESOLVED' | 'DISMISSED';
export type ReportAction = 'DISMISS' | 'HIDE_CONTENT' | 'RESTORE_CONTENT';

export interface Report {
  id: number;
  targetType: ReportTargetType;
  targetId: number;
  targetTitle?: string | null;
  reporterId?: number;
  reporterName: string;
  reason: string;
  status: ReportStatus;
  resolutionNote?: string | null;
  createdAt: string;
}
