import { useCallback, useEffect, useState } from 'react';
import type { FormEvent } from 'react';
import { Link, useParams } from 'react-router-dom';
import { adminApi, claimsApi, issuesApi } from '../../shared/api';
import { ClaimStatusBadge, IssueStatusBadge, IssueTypeBadge } from '../../shared/components/Badges';
import EvidenceSection from '../../shared/components/EvidenceSection';
import ReportButton from '../../shared/components/ReportButton';
import { EmptyState, ErrorAlert, Loading } from '../../shared/components/States';
import { useAuth } from '../../shared/context/AuthContext';
import { useI18n } from '../../shared/i18n';
import type { Claim, Issue, TimelineEntry } from '../../shared/types';
import { safeUrl } from '../../shared/utils/format';

const NEXT_STATUSES = ['UNDER_INVESTIGATION', 'IN_COURT', 'RESOLVED', 'STALLED'];

export default function IssueDetailsPage() {
  const { id } = useParams();
  const { t, num, date } = useI18n();
  const { hasRole } = useAuth();
  const [issue, setIssue] = useState<Issue | null>(null);
  const [timeline, setTimeline] = useState<TimelineEntry[]>([]);
  const [linkedClaims, setLinkedClaims] = useState<Claim[]>([]);
  const [error, setError] = useState<unknown>(null);
  const [notice, setNotice] = useState('');

  const [tlTitle, setTlTitle] = useState('');
  const [tlDetails, setTlDetails] = useState('');
  const [tlSource, setTlSource] = useState('');
  const [nextStatus, setNextStatus] = useState('UNDER_INVESTIGATION');
  const [statusNote, setStatusNote] = useState('');
  const [busy, setBusy] = useState(false);

  const load = useCallback(async () => {
    if (!id) return;
    try {
      const [issueData, timelineData] = await Promise.all([
        issuesApi.get(id),
        issuesApi.timeline(id).catch(() => [] as TimelineEntry[]),
      ]);
      setIssue(issueData);
      setTimeline(timelineData);
    } catch (err) {
      setError(err);
    }
    // Linked claims: ask the API for this issue's claims and also filter
    // client-side, so the list stays correct either way.
    try {
      const page = await claimsApi.list({ issueId: Number(id), page: 0, size: 50 });
      setLinkedClaims(page.content.filter((c) => c.issueId === Number(id)));
    } catch {
      setLinkedClaims([]);
    }
  }, [id]);

  useEffect(() => {
    void load();
  }, [load]);

  if (error && !issue) {
    return (
      <>
        <Link to="/">{t('details.back')}</Link>
        <div className="mt-3"><ErrorAlert error={error} /></div>
      </>
    );
  }
  if (!issue) return <Loading />;

  const canModerate = hasRole('VERIFIER', 'ADMIN');
  const source = safeUrl(issue.sourceLink);

  const addTimeline = async (e: FormEvent) => {
    e.preventDefault();
    setBusy(true);
    setError(null);
    try {
      await issuesApi.addTimeline(issue.id, tlTitle.trim(), tlDetails.trim(), tlSource.trim() || undefined);
      setTlTitle('');
      setTlDetails('');
      setTlSource('');
      setNotice(t('details.timelineAdded'));
      await load();
    } catch (err) {
      setError(err);
    } finally {
      setBusy(false);
    }
  };

  const changeStatus = async (e: FormEvent) => {
    e.preventDefault();
    setBusy(true);
    setError(null);
    try {
      await adminApi.updateStatus(issue.id, nextStatus, statusNote.trim() || undefined);
      setStatusNote('');
      setNotice(t('details.statusUpdated'));
      await load();
    } catch (err) {
      setError(err);
    } finally {
      setBusy(false);
    }
  };

  const facts: Array<[string, string]> = [];
  if (issue.estimatedAmountBdt != null)
    facts.push([t('details.estimatedAmount'), `${num(issue.estimatedAmountBdt)} ${t('currency.bdt')}`]);
  if (issue.accusedOrganization) facts.push([t('details.organization'), issue.accusedOrganization]);
  if (issue.crimeType) facts.push([t('details.crimeType'), issue.crimeType]);
  if (issue.policeCaseNumber) facts.push([t('details.policeCaseNumber'), issue.policeCaseNumber]);
  if (issue.claimText) facts.push([t('details.claimText'), issue.claimText]);
  if (issue.spreadPlatform) facts.push([t('details.spreadPlatform'), issue.spreadPlatform]);
  if (issue.affectedAuthority) facts.push([t('details.authority'), issue.affectedAuthority]);
  if (issue.affectedPeopleCount != null)
    facts.push([t('details.affectedPeople'), num(issue.affectedPeopleCount)]);

  return (
    <>
      <div className="mb-3">
        <ErrorAlert error={error} />
        {notice && <div className="alert alert-success mb-0">{notice}</div>}
      </div>
      <Link to="/" className="text-decoration-none">{t('details.back')}</Link>
      <article className="mt-3">
        <section className="card surface-card detail-header">
          <div className="card-body p-4 p-lg-5">
            <div className="d-flex flex-wrap align-items-center gap-2 mb-3">
              <IssueTypeBadge type={issue.type} />
              <IssueStatusBadge status={issue.status} />
            </div>
            <h1 className="display-6 fw-bold">{issue.title}</h1>
            <p className="detail-description text-secondary mt-3 mb-4">{issue.description}</p>
            <div className="d-flex flex-wrap gap-3 meta-line mb-4">
              <span>{t('common.district', { district: issue.district })}</span>
              <span>{t('common.created', { date: date(issue.createdAt) })}</span>
              <span>{t('common.submittedBy', { name: issue.submittedByName })}</span>
              {issue.daysUnresolved > 0 && (
                <span className="fw-semibold text-dark">
                  {t('details.unresolvedDays', { n: num(issue.daysUnresolved) })}
                </span>
              )}
              <span className="fw-semibold text-dark">
                {t('details.severity', { n: num(issue.severity) })}
              </span>
            </div>
            {facts.length > 0 && (
              <div className="row g-3 border-top pt-3">
                {facts.map(([label, value]) => (
                  <div className="col-12 col-md-6" key={label}>
                    <div className="small text-secondary">{label}</div>
                    <div className="fw-semibold text-break">{value}</div>
                  </div>
                ))}
              </div>
            )}
            {source && (
              <div className="mt-4">
                <a href={source} target="_blank" rel="noreferrer">{t('common.source')}</a>
              </div>
            )}
            {issue.status === 'REJECTED' && issue.rejectionReason && (
              <div className="alert alert-warning mt-4 mb-0">
                {t('details.rejectionReason', { reason: issue.rejectionReason })}
              </div>
            )}
            <div className="mt-4">
              <ReportButton targetType="ISSUE" targetId={issue.id} />
            </div>
          </div>
        </section>
      </article>

      <section className="card surface-card p-4 mt-4">
        <h2 className="h3">{t('details.linkedClaims')}</h2>
        {linkedClaims.length === 0 ? (
          <p className="text-secondary mb-0">{t('details.noLinkedClaims')}</p>
        ) : (
          <ul className="list-group list-group-flush">
            {linkedClaims.map((claim) => (
              <li key={claim.id} className="list-group-item px-0 d-flex flex-wrap gap-2 align-items-center">
                <ClaimStatusBadge status={claim.status} />
                <Link to={`/claims/${claim.id}`}>{claim.title}</Link>
              </li>
            ))}
          </ul>
        )}
      </section>

      <EvidenceSection issueId={issue.id} />

      <section className="card surface-card mt-4">
        <div className="card-body p-4">
        <div className="d-flex align-items-center justify-content-between flex-wrap gap-2">
          <h2 className="h3 mb-0">{t('details.timelineTitle')}</h2>
          <span className="small text-secondary">{t('details.timelineCount', { n: num(timeline.length) })}</span>
        </div>
        {timeline.length === 0 ? (
          <EmptyState message={t('details.emptyTimeline')} />
        ) : (
          <ol className="timeline-list mt-4 mb-0">
            {timeline.map((entry) => {
              const entrySource = safeUrl(entry.sourceLink);
              return (
                <li key={entry.id} className="timeline-item">
                  <div className="d-flex flex-wrap gap-2 align-items-center">
                    <strong>{entry.title}</strong>
                    {entry.systemGenerated && <span className="system-tag">{t('common.system')}</span>}
                  </div>
                  <div className="meta-line">
                    {date(entry.entryDate || entry.createdAt)}
                    {entry.addedByName && <> · {t('details.addedBy', { name: entry.addedByName })}</>}
                  </div>
                  <p className="timeline-details mb-1">{entry.details}</p>
                  {entrySource && (
                    <a href={entrySource} target="_blank" rel="noreferrer">{t('common.source')}</a>
                  )}
                </li>
              );
            })}
          </ol>
        )}

        {canModerate && (
          <div className="row g-4 border-top pt-3 mt-2">
            <form onSubmit={addTimeline} className="col-md-7">
              <h3 className="h6">{t('details.timelineFormTitle')}</h3>
              <div className="mb-2">
                <label className="form-label" htmlFor="tl-title">{t('details.title')}</label>
                <input id="tl-title" className="form-control" required value={tlTitle}
                  onChange={(e) => setTlTitle(e.target.value)} />
              </div>
              <div className="mb-2">
                <label className="form-label" htmlFor="tl-details">{t('details.details')}</label>
                <textarea id="tl-details" className="form-control" rows={3} required value={tlDetails}
                  onChange={(e) => setTlDetails(e.target.value)} />
              </div>
              <div className="mb-2">
                <label className="form-label" htmlFor="tl-source">{t('details.sourceOptional')}</label>
                <input id="tl-source" type="url" className="form-control" placeholder="https://"
                  value={tlSource} onChange={(e) => setTlSource(e.target.value)} />
              </div>
              <button type="submit" className="btn btn-primary btn-sm" disabled={busy}>
                {busy ? t('btn.loading') : t('details.addTimeline')}
              </button>
            </form>
            <form onSubmit={changeStatus} className="col-md-5">
              <h3 className="h6">{t('details.statusTitle')}</h3>
              <div className="mb-2">
                <label className="form-label" htmlFor="st-next">{t('details.nextStatus')}</label>
                <select id="st-next" className="form-select" value={nextStatus}
                  onChange={(e) => setNextStatus(e.target.value)}>
                  {NEXT_STATUSES.map((s) => (
                    <option key={s} value={s}>{t(`status.${s}`)}</option>
                  ))}
                </select>
              </div>
              <div className="mb-2">
                <label className="form-label" htmlFor="st-note">{t('details.noteOptional')}</label>
                <input id="st-note" className="form-control" value={statusNote}
                  onChange={(e) => setStatusNote(e.target.value)} />
              </div>
              <button type="submit" className="btn btn-outline-primary btn-sm" disabled={busy}>
                {busy ? t('btn.loading') : t('details.update')}
              </button>
            </form>
          </div>
        )}
        </div>
      </section>
    </>
  );
}
