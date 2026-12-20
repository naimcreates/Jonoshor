import { useCallback, useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { claimsApi } from '../../shared/api';
import { ClaimStatusBadge } from '../../shared/components/Badges';
import EvidenceSection from '../../shared/components/EvidenceSection';
import ReportButton from '../../shared/components/ReportButton';
import { ErrorAlert, Loading } from '../../shared/components/States';
import { useI18n } from '../../shared/i18n';
import type { Claim, CorrectionEntry, VerificationRecord } from '../../shared/types';
import { safeUrl } from '../../shared/utils/format';

export default function ClaimDetailsPage() {
  const { id } = useParams();
  const { t, date } = useI18n();
  const [claim, setClaim] = useState<Claim | null>(null);
  const [verifications, setVerifications] = useState<VerificationRecord[]>([]);
  const [corrections, setCorrections] = useState<CorrectionEntry[]>([]);
  const [error, setError] = useState<unknown>(null);

  const load = useCallback(async () => {
    if (!id) return;
    try {
      setClaim(await claimsApi.get(id));
    } catch (err) {
      setError(err);
      return;
    }
    const [v, c] = await Promise.all([
      claimsApi.verifications(id).catch(() => [] as VerificationRecord[]),
      claimsApi.corrections(id).catch(() => [] as CorrectionEntry[]),
    ]);
    setVerifications(v);
    setCorrections(c);
  }, [id]);

  useEffect(() => {
    void load();
  }, [load]);

  if (error && !claim) {
    return (
      <>
        <Link to="/claims">{t('claims.back')}</Link>
        <div className="mt-3"><ErrorAlert error={error} /></div>
      </>
    );
  }
  if (!claim) return <Loading />;

  const source = safeUrl(claim.sourceLink);
  const latest = verifications[0];

  return (
    <>
      <div className="mb-3">
        <ErrorAlert error={error} />
      </div>
      <Link to="/claims" className="text-decoration-none">{t('claims.back')}</Link>
      <article className="mt-3">
        <section className="card surface-card detail-header">
          <div className="card-body p-4 p-lg-5">
            <div className="d-flex flex-wrap align-items-center gap-2 mb-3">
              <span className="small fw-bold text-secondary">{t('nav.claims')}</span>
              <ClaimStatusBadge status={claim.status} />
            </div>
            <h1 className="display-6 fw-bold">{claim.title}</h1>
            <p className="detail-description text-secondary mt-3 mb-4">{claim.statement}</p>
            <div className="d-flex flex-wrap gap-3 meta-line mb-4">
              <span>{t('common.submittedBy', { name: claim.submittedByName })}</span>
              <span>{t('common.created', { date: date(claim.createdAt) })}</span>
              {claim.issueId != null && (
                <span>
                  {t('claims.linkedIssue')}:{' '}
                  <Link to={`/issues/${claim.issueId}`}>{claim.issueTitle || `#${claim.issueId}`}</Link>
                </span>
              )}
            </div>
            {source && (
              <div className="mt-4">
                <a href={source} target="_blank" rel="noreferrer">{t('common.source')}</a>
              </div>
            )}
            <div className="mt-4">
              <ReportButton targetType="CLAIM" targetId={claim.id} />
            </div>
          </div>
        </section>
      </article>

      {latest && (
        <section className="card surface-card p-4 mt-4">
          <div className="d-flex flex-wrap gap-2 align-items-center mb-2">
            <ClaimStatusBadge status={latest.verdict} />
            <span className="text-secondary small">
              {t('claims.level')}: {t(`level.${latest.level}`)} ·{' '}
              {t('claims.verifiedBy', { name: latest.verifierName })} · {date(latest.createdAt)}
            </span>
          </div>
          <h2 className="h6 text-secondary">{t('claims.rationale')}</h2>
          <p className="detail-description">{latest.rationale}</p>
          {latest.sourceLinks?.length > 0 && (
            <>
              <h3 className="h6 text-secondary">{t('claims.sources')}</h3>
              <ul className="mb-0">
                {latest.sourceLinks.map((link) => {
                  const url = safeUrl(link);
                  return (
                    <li key={link}>
                      {url ? (
                        <a href={url} target="_blank" rel="noreferrer">{link}</a>
                      ) : (
                        link
                      )}
                    </li>
                  );
                })}
              </ul>
            </>
          )}
        </section>
      )}

      <EvidenceSection claimId={claim.id} />

      <section className="card surface-card p-4 mt-4">
        <h2 className="h3">{t('claims.verifications')}</h2>
        {verifications.length === 0 ? (
          <p className="text-secondary mb-0">{t('claims.noVerifications')}</p>
        ) : (
          <ol className="timeline-list mt-4 mb-0">
            {verifications.map((record) => (
              <li key={record.id} className="timeline-item">
                <div className="d-flex flex-wrap gap-2 align-items-center">
                  <ClaimStatusBadge status={record.verdict} />
                  <span className="meta-line">
                    {t(`level.${record.level}`)} · {t('claims.verifiedBy', { name: record.verifierName })} · {date(record.createdAt)}
                  </span>
                </div>
                <p className="detail-description mb-1 mt-1">{record.rationale}</p>
                {record.sourceLinks?.length > 0 && (
                  <ul className="small mb-0">
                    {record.sourceLinks.map((link) => {
                      const url = safeUrl(link);
                      return (
                        <li key={link}>
                          {url ? (
                            <a href={url} target="_blank" rel="noreferrer">{link}</a>
                          ) : (
                            link
                          )}
                        </li>
                      );
                    })}
                  </ul>
                )}
              </li>
            ))}
          </ol>
        )}
      </section>

      <section className="card surface-card p-4 mt-4">
        <h2 className="h3">{t('claims.corrections')}</h2>
        {corrections.length === 0 ? (
          <p className="text-secondary mb-0">{t('claims.noCorrections')}</p>
        ) : (
          <ul className="list-group list-group-flush">
            {corrections.map((entry) => (
              <li key={entry.id} className="list-group-item px-0">
                <div>
                  <strong>{entry.action}</strong>
                  {entry.oldValue && entry.newValue && (
                    <span>: {entry.oldValue} → {entry.newValue}</span>
                  )}
                </div>
                {entry.note && <div className="small">{entry.note}</div>}
                <div className="meta-line">
                  {entry.actorName} · {date(entry.createdAt)}
                </div>
              </li>
            ))}
          </ul>
        )}
      </section>
    </>
  );
}
