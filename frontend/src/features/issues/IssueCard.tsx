import { Link } from 'react-router-dom';
import { IssueStatusBadge, IssueTypeBadge } from '../../shared/components/Badges';
import { useI18n } from '../../shared/i18n';
import type { Issue } from '../../shared/types';

/* Card markup follows the original home.js issue card. */
export default function IssueCard({ issue }: { issue: Issue }) {
  const { t, num, date } = useI18n();
  return (
    <article className="card surface-card issue-card">
      <div className="card-body d-flex flex-column p-4">
        <div className="d-flex flex-wrap justify-content-between align-items-start gap-2 mb-3">
          <IssueTypeBadge type={issue.type} />
          <IssueStatusBadge status={issue.status} />
        </div>
        <Link className="h5 issue-card-title mb-2" to={`/issues/${issue.id}`}>
          {issue.title}
        </Link>
        <p className="text-secondary flex-grow-1">{issue.description}</p>
        <div className="meta-line">{t('common.district', { district: issue.district })}</div>
        {issue.daysUnresolved > 0 && (
          <div className="small fw-semibold mt-2">
            {t('details.unresolvedDays', { n: num(issue.daysUnresolved) })}
          </div>
        )}
        <div className="d-flex justify-content-between align-items-center mt-3 pt-3 border-top">
          <span className="small text-secondary">{date(issue.createdAt)}</span>
          <Link className="btn btn-sm btn-outline-primary" to={`/issues/${issue.id}`}>
            {t('btn.details')}
          </Link>
        </div>
      </div>
    </article>
  );
}
