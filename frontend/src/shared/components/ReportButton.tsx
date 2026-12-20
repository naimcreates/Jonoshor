import { useState } from 'react';
import type { FormEvent } from 'react';
import { Link } from 'react-router-dom';
import { reportsApi } from '../api';
import { useAuth } from '../context/AuthContext';
import { useI18n } from '../i18n';
import type { ReportTargetType } from '../types';
import { ErrorAlert } from './States';

interface Props {
  targetType: ReportTargetType;
  targetId: number;
}

export default function ReportButton({ targetType, targetId }: Props) {
  const { t } = useI18n();
  const { user } = useAuth();
  const [open, setOpen] = useState(false);
  const [reason, setReason] = useState('');
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<unknown>(null);
  const [done, setDone] = useState(false);

  if (!user) {
    return (
      <Link className="btn btn-sm btn-outline-secondary" to="/login">
        {t('reports.loginToReport')}
      </Link>
    );
  }
  if (done) return <div className="alert alert-success py-2 mb-0">{t('reports.success')}</div>;

  const submit = async (e: FormEvent) => {
    e.preventDefault();
    setBusy(true);
    setError(null);
    try {
      await reportsApi.create(targetType, targetId, reason.trim());
      setDone(true);
    } catch (err) {
      setError(err);
    } finally {
      setBusy(false);
    }
  };

  if (!open) {
    return (
      <button type="button" className="btn btn-sm btn-outline-secondary" onClick={() => setOpen(true)}>
        {t('reports.report')}
      </button>
    );
  }

  return (
    <form onSubmit={submit} className="surface-card p-3 mt-2">
      <h3 className="h6">{t('reports.title')}</h3>
      <ErrorAlert error={error} />
      <label className="form-label" htmlFor={`report-reason-${targetType}-${targetId}`}>
        {t('reports.reason')}
      </label>
      <textarea
        id={`report-reason-${targetType}-${targetId}`}
        className="form-control"
        rows={3}
        required
        minLength={5}
        value={reason}
        onChange={(e) => setReason(e.target.value)}
      />
      <div className="form-text">{t('reports.reasonHelp')}</div>
      <div className="d-flex gap-2 mt-3">
        <button type="submit" className="btn btn-danger btn-sm" disabled={busy}>
          {busy ? t('btn.loading') : t('reports.submit')}
        </button>
        <button type="button" className="btn btn-outline-secondary btn-sm" onClick={() => setOpen(false)}>
          {t('btn.cancel')}
        </button>
      </div>
    </form>
  );
}
