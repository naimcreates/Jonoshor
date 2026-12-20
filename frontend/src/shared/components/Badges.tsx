import { useI18n } from '../i18n';
import type { ClaimStatus, IssueStatus, ReportStatus } from '../types';

/* Badge classes come from the original site.css (.status-badge + variants). */

const ISSUE_BADGE: Record<IssueStatus, string> = {
  PENDING_APPROVAL: 'status-pending',
  REJECTED: 'status-rejected',
  REPORTED: 'status-reported',
  UNDER_INVESTIGATION: 'status-investigation',
  IN_COURT: 'status-court',
  RESOLVED: 'status-resolved',
  STALLED: 'status-stalled',
};

export function IssueStatusBadge({ status }: { status: IssueStatus }) {
  const { t } = useI18n();
  return <span className={`status-badge ${ISSUE_BADGE[status] ?? 'status-reported'}`}>{t(`status.${status}`)}</span>;
}

/** Original site showed the type as plain bold secondary text, not a badge. */
export function IssueTypeBadge({ type }: { type: string }) {
  const { t } = useI18n();
  return <span className="small fw-bold text-secondary">{t(`type.${type}`)}</span>;
}

const CLAIM_BADGE: Record<ClaimStatus, string> = {
  UNVERIFIED: 'status-unverified',
  UNDER_REVIEW: 'claim-under-review',
  VERIFIED: 'claim-verified',
  FALSE: 'claim-false',
  MISLEADING: 'claim-misleading',
};

/** Plain text verdict badge in the original status-badge style. */
export function ClaimStatusBadge({ status }: { status: ClaimStatus }) {
  const { t } = useI18n();
  return <span className={`status-badge ${CLAIM_BADGE[status] ?? 'status-unverified'}`}>{t(`claimStatus.${status}`)}</span>;
}

const REPORT_BADGE: Record<ReportStatus, string> = {
  OPEN: 'report-open',
  RESOLVED: 'report-resolved',
  DISMISSED: 'report-dismissed',
};

export function ReportStatusBadge({ status }: { status: ReportStatus }) {
  const { t } = useI18n();
  return <span className={`status-badge ${REPORT_BADGE[status] ?? 'report-open'}`}>{t(`reportStatus.${status}`)}</span>;
}
