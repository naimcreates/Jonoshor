import { Link } from 'react-router-dom';
import { ClaimStatusBadge } from '../../shared/components/Badges';
import { useI18n } from '../../shared/i18n';
import type { Claim } from '../../shared/types';

/* Same card shape as the original issue card, for claims. */
export default function ClaimCard({ claim }: { claim: Claim }) {
  const { t, date } = useI18n();
  return (
    <article className="card surface-card issue-card">
      <div className="card-body d-flex flex-column p-4">
        <div className="d-flex flex-wrap justify-content-between align-items-start gap-2 mb-3">
          <span className="small fw-bold text-secondary">{t('nav.claims')}</span>
          <ClaimStatusBadge status={claim.status} />
        </div>
        <Link className="h5 issue-card-title mb-2" to={`/claims/${claim.id}`}>
          {claim.title}
        </Link>
        <p className="text-secondary flex-grow-1">{claim.statement}</p>
        <div className="meta-line">{t('common.submittedBy', { name: claim.submittedByName })}</div>
        <div className="d-flex justify-content-between align-items-center mt-3 pt-3 border-top">
          <span className="small text-secondary">{date(claim.createdAt)}</span>
          <Link className="btn btn-sm btn-outline-primary" to={`/claims/${claim.id}`}>
            {t('btn.details')}
          </Link>
        </div>
      </div>
    </article>
  );
}
