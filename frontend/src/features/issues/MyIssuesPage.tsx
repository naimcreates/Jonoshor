import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { issuesApi } from '../../shared/api';
import { EmptyState, ErrorAlert, Loading } from '../../shared/components/States';
import { useI18n } from '../../shared/i18n';
import type { Issue } from '../../shared/types';
import IssueCard from './IssueCard';

export default function MyIssuesPage() {
  const { t } = useI18n();
  const [issues, setIssues] = useState<Issue[] | null>(null);
  const [error, setError] = useState<unknown>(null);

  useEffect(() => {
    issuesApi.my().then(setIssues).catch((err) => {
      setError(err);
      setIssues([]);
    });
  }, []);

  return (
    <>
      <div className="d-flex justify-content-between align-items-center flex-wrap gap-3 mb-4">
        <div>
          <span className="eyebrow">{t('my.eyebrow')}</span>
          <h1 className="h2 mt-2 mb-0">{t('my.title')}</h1>
        </div>
        <Link className="btn btn-primary" to="/submit">{t('my.newIssue')}</Link>
      </div>
      <ErrorAlert error={error} />
      {issues === null ? (
        <Loading />
      ) : issues.length === 0 ? (
        <EmptyState message={t('my.empty')} />
      ) : (
        <div className="row g-3">
          {issues.map((issue) => (
            <div className="col-12 col-md-6 col-xl-4" key={issue.id}>
              <div>
                <IssueCard issue={issue} />
                {issue.status === 'REJECTED' && issue.rejectionReason && (
                  <div className="alert alert-danger py-2 mt-2 mb-0">
                    {t('details.rejectionReason', { reason: issue.rejectionReason })}
                  </div>
                )}
              </div>
            </div>
          ))}
        </div>
      )}
    </>
  );
}
