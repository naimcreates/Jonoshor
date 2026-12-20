import { useCallback, useEffect, useState } from 'react';
import type { FormEvent } from 'react';
import { Link } from 'react-router-dom';
import { adminApi, reportsApi } from '../../shared/api';
import { IssueStatusBadge, IssueTypeBadge, ReportStatusBadge } from '../../shared/components/Badges';
import { EmptyState, ErrorAlert, Loading } from '../../shared/components/States';
import { useI18n } from '../../shared/i18n';
import type { AdminStats, Issue, Report, ReportAction } from '../../shared/types';

const NEXT_STATUSES = ['UNDER_INVESTIGATION', 'IN_COURT', 'RESOLVED', 'STALLED'];
const REPORT_FILTERS = ['', 'OPEN', 'RESOLVED', 'DISMISSED'];

export default function AdminPage() {
  const { t, num, date } = useI18n();
  const [stats, setStats] = useState<AdminStats | null>(null);
  const [pending, setPending] = useState<Issue[] | null>(null);
  const [reports, setReports] = useState<Report[] | null>(null);
  const [reportFilter, setReportFilter] = useState('OPEN');
  const [error, setError] = useState<unknown>(null);
  const [rejectId, setRejectId] = useState<number | null>(null);
  const [rejectReason, setRejectReason] = useState('');
  const [resolveNotes, setResolveNotes] = useState<Record<number, string>>({});
  const [statusIssueId, setStatusIssueId] = useState('');
  const [statusValue, setStatusValue] = useState('UNDER_INVESTIGATION');
  const [statusNote, setStatusNote] = useState('');
  const [notice, setNotice] = useState('');

  const load = useCallback(async () => {
    setError(null);
    try {
      const [statsData, pendingData] = await Promise.all([
        adminApi.stats(),
        adminApi.pendingIssues(),
      ]);
      setStats(statsData);
      setPending(pendingData);
    } catch (err) {
      setError(err);
      setPending([]);
    }
  }, []);

  const loadReports = useCallback(async () => {
    try {
      setReports(await reportsApi.adminList(reportFilter || undefined));
    } catch (err) {
      setError(err);
      setReports([]);
    }
  }, [reportFilter]);

  useEffect(() => {
    void load();
  }, [load]);

  useEffect(() => {
    void loadReports();
  }, [loadReports]);

  const approve = async (issue: Issue) => {
    setError(null);
    try {
      await adminApi.approve(issue.id);
      await load();
    } catch (err) {
      setError(err);
    }
  };

  const reject = async (e: FormEvent, issue: Issue) => {
    e.preventDefault();
    setError(null);
    try {
      await adminApi.reject(issue.id, rejectReason.trim());
      setRejectId(null);
      setRejectReason('');
      await load();
    } catch (err) {
      setError(err);
    }
  };

  const changeStatus = async (e: FormEvent) => {
    e.preventDefault();
    setError(null);
    setNotice('');
    try {
      await adminApi.updateStatus(Number(statusIssueId), statusValue, statusNote.trim() || undefined);
      setNotice(t('details.statusUpdated'));
      setStatusNote('');
      await load();
    } catch (err) {
      setError(err);
    }
  };

  const resolve = async (report: Report, action: ReportAction) => {
    setError(null);
    try {
      await reportsApi.resolve(report.id, action, resolveNotes[report.id]?.trim() || undefined);
      await loadReports();
    } catch (err) {
      setError(err);
    }
  };

  return (
    <>
      <div className="d-flex justify-content-between align-items-center flex-wrap gap-3 mb-4">
        <div>
          <span className="eyebrow">{t('admin.eyebrow')}</span>
          <h1 className="h2 mt-2 mb-0">{t('admin.title')}</h1>
        </div>
        <button type="button" className="btn btn-outline-secondary btn-sm" onClick={() => { void load(); void loadReports(); }}>
          {t('btn.refresh')}
        </button>
      </div>
      <ErrorAlert error={error} />
      {notice && <div className="alert alert-success py-2">{notice}</div>}

      {stats && (
        <>
          <section className="mb-5">
            <h2 className="h4 mb-3">{t('admin.statusStats')}</h2>
            <div className="row g-3">
              {Object.entries(stats.countsByStatus).map(([status, count]) => (
                <div className="col-6 col-md-4 col-xl-3" key={status}>
                  <div className="card surface-card stat-card">
                    <div className="card-body">
                      <div className="small text-secondary">{t(`status.${status}`)}</div>
                      <div className="stat-number">{num(count)}</div>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </section>
          <section className="mb-5">
            <h2 className="h4 mb-3">{t('admin.typeStats')}</h2>
            <div className="row g-3">
              {Object.entries(stats.countsByType).map(([type, count]) => (
                <div className="col-6 col-md-4 col-xl-3" key={type}>
                  <div className="card surface-card stat-card">
                    <div className="card-body">
                      <div className="small text-secondary">{t(`type.${type}`)}</div>
                      <div className="stat-number">{num(count)}</div>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </section>
        </>
      )}

      <section className="mb-4">
        <h2 className="h4 mb-3">{t('admin.pending')}</h2>
        {pending === null ? (
          <Loading />
        ) : pending.length === 0 ? (
          <EmptyState message={t('admin.emptyPending')} />
        ) : (
          <div className="row g-3">
            {pending.map((issue) => (
              <div className="col-12 col-xl-6" key={issue.id}>
              <article className="card surface-card h-100 p-4">
                <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
                  <IssueTypeBadge type={issue.type} />
                  <IssueStatusBadge status={issue.status} />
                </div>
                <h3 className="h5">
                  <Link to={`/issues/${issue.id}`}>{issue.title}</Link>
                </h3>
                <p className="text-secondary">{issue.description}</p>
                <div className="meta-line mb-3">
                  {t('admin.districtSubmitter', { district: issue.district, name: issue.submittedByName })}
                  {' · '}{date(issue.createdAt)}
                </div>
                <div className="d-flex flex-wrap gap-2">
                  <button type="button" className="btn btn-success btn-sm" onClick={() => void approve(issue)}>
                    {t('admin.approve')}
                  </button>
                  <button
                    type="button"
                    className="btn btn-outline-danger btn-sm"
                    onClick={() => setRejectId(rejectId === issue.id ? null : issue.id)}
                  >
                    {t('admin.reject')}
                  </button>
                  <Link className="btn btn-sm btn-outline-secondary" to={`/issues/${issue.id}`}>
                    {t('btn.details')}
                  </Link>
                </div>
                {rejectId === issue.id && (
                  <form onSubmit={(e) => void reject(e, issue)} className="border-top pt-3 mt-3">
                    <label className="form-label" htmlFor={`reject-${issue.id}`}>{t('admin.reason')}</label>
                    <textarea
                      id={`reject-${issue.id}`}
                      className="form-control"
                      rows={3}
                      required
                      minLength={10}
                      value={rejectReason}
                      onChange={(e) => setRejectReason(e.target.value)}
                    />
                    <div className="form-text">{t('admin.rejectHelp')}</div>
                    <div className="d-flex gap-2 mt-2">
                      <button type="submit" className="btn btn-danger btn-sm">{t('admin.confirmReject')}</button>
                      <button type="button" className="btn btn-outline-secondary btn-sm" onClick={() => setRejectId(null)}>
                        {t('btn.cancel')}
                      </button>
                    </div>
                  </form>
                )}
              </article>
              </div>
            ))}
          </div>
        )}
      </section>

      <section className="card surface-card p-4 mb-4">
        <h2 className="h4">{t('details.statusTitle')}</h2>
        <form onSubmit={changeStatus} className="row g-3">
          <div className="col-md-3">
            <label className="form-label" htmlFor="adm-issue-id">{t('reportTarget.ISSUE')} ID</label>
            <input id="adm-issue-id" type="number" min="1" className="form-control" required
              value={statusIssueId} onChange={(e) => setStatusIssueId(e.target.value)} />
          </div>
          <div className="col-md-4">
            <label className="form-label" htmlFor="adm-status">{t('details.nextStatus')}</label>
            <select id="adm-status" className="form-select" value={statusValue}
              onChange={(e) => setStatusValue(e.target.value)}>
              {NEXT_STATUSES.map((s) => (
                <option key={s} value={s}>{t(`status.${s}`)}</option>
              ))}
            </select>
          </div>
          <div className="col-md-5">
            <label className="form-label" htmlFor="adm-note">{t('details.noteOptional')}</label>
            <input id="adm-note" type="text" className="form-control"
              value={statusNote} onChange={(e) => setStatusNote(e.target.value)} />
          </div>
          <div className="col-12">
            <button type="submit" className="btn btn-primary btn-sm">{t('details.update')}</button>
          </div>
        </form>
      </section>

      <section>
        <div className="d-flex flex-wrap align-items-center justify-content-between gap-2 mb-3">
          <h2 className="h4 mb-0">{t('admin.reports')}</h2>
          <select
            className="form-select form-select-sm"
            style={{ width: 'auto' }}
            aria-label={t('filter.status')}
            value={reportFilter}
            onChange={(e) => setReportFilter(e.target.value)}
          >
            {REPORT_FILTERS.map((s) => (
              <option key={s || 'ALL'} value={s}>
                {s ? t(`reportStatus.${s}`) : t('admin.allReports')}
              </option>
            ))}
          </select>
        </div>
        {reports === null ? (
          <Loading />
        ) : reports.length === 0 ? (
          <EmptyState message={t('admin.reportsEmpty')} />
        ) : (
          <div className="d-flex flex-column gap-3">
            {reports.map((report) => (
              <article key={report.id} className="card surface-card p-4">
                <div className="d-flex flex-wrap gap-2 align-items-center mb-1">
                  <ReportStatusBadge status={report.status} />
                  <span className="meta-line">
                    {t('admin.reportedBy', { name: report.reporterName })} · {date(report.createdAt)}
                  </span>
                </div>
                <div className="mb-1">
                  <strong>
                    {t('admin.reportTarget', {
                      type: t(`reportTarget.${report.targetType}`),
                      id: num(report.targetId),
                    })}
                  </strong>
                  {report.targetTitle && <span>: {report.targetTitle}</span>}{' '}
                  <Link to={report.targetType === 'ISSUE' ? `/issues/${report.targetId}` : `/claims/${report.targetId}`}>
                    {t('btn.details')}
                  </Link>
                </div>
                <p className="mb-2">{t('admin.reportReason', { reason: report.reason })}</p>
                {report.resolutionNote && <p className="small text-secondary">{report.resolutionNote}</p>}
                {report.status === 'OPEN' && (
                  <div className="row g-2 align-items-end">
                    <div className="col-md-6">
                      <label className="form-label" htmlFor={`resolve-note-${report.id}`}>
                        {t('admin.resolutionNote')}
                      </label>
                      <input
                        id={`resolve-note-${report.id}`}
                        type="text"
                        className="form-control form-control-sm"
                        value={resolveNotes[report.id] ?? ''}
                        onChange={(e) =>
                          setResolveNotes((notes) => ({ ...notes, [report.id]: e.target.value }))
                        }
                      />
                    </div>
                    <div className="col-md-6 d-flex flex-wrap gap-2">
                      <button type="button" className="btn btn-sm btn-outline-secondary"
                        onClick={() => void resolve(report, 'DISMISS')}>
                        {t('admin.actionDismiss')}
                      </button>
                      <button type="button" className="btn btn-sm btn-danger"
                        onClick={() => void resolve(report, 'HIDE_CONTENT')}>
                        {t('admin.actionHide')}
                      </button>
                      <button type="button" className="btn btn-sm btn-outline-primary"
                        onClick={() => void resolve(report, 'RESTORE_CONTENT')}>
                        {t('admin.actionRestore')}
                      </button>
                    </div>
                  </div>
                )}
              </article>
            ))}
          </div>
        )}
      </section>
    </>
  );
}
