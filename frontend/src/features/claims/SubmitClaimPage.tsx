import { useState } from 'react';
import type { FormEvent } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { claimsApi } from '../../shared/api';
import { ErrorAlert } from '../../shared/components/States';
import { useI18n } from '../../shared/i18n';

export default function SubmitClaimPage() {
  const { t } = useI18n();
  const [params] = useSearchParams();
  const [title, setTitle] = useState('');
  const [statement, setStatement] = useState('');
  const [sourceLink, setSourceLink] = useState('');
  const [issueId, setIssueId] = useState(params.get('issueId') ?? '');
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<unknown>(null);
  const [doneId, setDoneId] = useState<number | null>(null);

  const submit = async (e: FormEvent) => {
    e.preventDefault();
    setBusy(true);
    setError(null);
    try {
      const claim = await claimsApi.create({
        title: title.trim(),
        statement: statement.trim(),
        sourceLink: sourceLink.trim() || undefined,
        issueId: issueId.trim() ? Number(issueId) : undefined,
      });
      setDoneId(claim.id);
    } catch (err) {
      setError(err);
    } finally {
      setBusy(false);
    }
  };

  if (doneId !== null) {
    return (
      <div className="narrow-page">
        <div className="alert alert-success">{t('submitClaim.success')}</div>
        <div className="d-flex gap-2">
          <Link className="btn btn-primary" to={`/claims/${doneId}`}>{t('btn.details')}</Link>
          <Link className="btn btn-outline-secondary" to="/my-claims">{t('nav.myClaims')}</Link>
        </div>
      </div>
    );
  }

  return (
    <div className="narrow-page">
      <div className="card surface-card">
        <div className="card-body p-4 p-lg-5">
          <span className="eyebrow">{t('submitClaim.eyebrow')}</span>
          <h1 className="h2 mt-2">{t('submitClaim.title')}</h1>
          <p className="text-secondary">{t('submitClaim.intro')}</p>
          <ErrorAlert error={error} />
          <form onSubmit={submit} noValidate>
        <div className="mb-3">
          <label className="form-label" htmlFor="sc-title">{t('submitClaim.titleLabel')}</label>
          <input id="sc-title" type="text" className="form-control" required minLength={5} maxLength={200}
            value={title} onChange={(e) => setTitle(e.target.value)} />
        </div>
        <div className="mb-3">
          <label className="form-label" htmlFor="sc-statement">{t('submitClaim.statement')}</label>
          <textarea id="sc-statement" className="form-control" rows={5} required minLength={10}
            value={statement} onChange={(e) => setStatement(e.target.value)} />
          <div className="form-text">{t('submitClaim.statementHelp')}</div>
        </div>
        <div className="row g-3">
          <div className="col-md-8">
            <label className="form-label" htmlFor="sc-source">{t('submitClaim.source')}</label>
            <input id="sc-source" type="url" className="form-control" placeholder="https://"
              value={sourceLink} onChange={(e) => setSourceLink(e.target.value)} />
          </div>
          <div className="col-md-4">
            <label className="form-label" htmlFor="sc-issue">{t('submitClaim.issueId')}</label>
            <input id="sc-issue" type="number" min="1" className="form-control"
              value={issueId} onChange={(e) => setIssueId(e.target.value)} />
            <div className="form-text">{t('submitClaim.issueIdHelp')}</div>
          </div>
        </div>
        <button type="submit" className="btn btn-primary mt-3" disabled={busy}>
          {busy ? t('btn.loading') : t('submitClaim.submit')}
        </button>
          </form>
        </div>
      </div>
    </div>
  );
}
