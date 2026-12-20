import { useCallback, useEffect, useState } from 'react';
import type { FormEvent } from 'react';
import { Link } from 'react-router-dom';
import { verifierApi } from '../../shared/api';
import { ClaimStatusBadge } from '../../shared/components/Badges';
import Pagination from '../../shared/components/Pagination';
import { EmptyState, ErrorAlert, Loading } from '../../shared/components/States';
import { useI18n } from '../../shared/i18n';
import type { Claim, PageResponse, VerificationLevel, Verdict } from '../../shared/types';

const VERDICTS: Verdict[] = ['VERIFIED', 'FALSE', 'MISLEADING'];
const LEVELS: VerificationLevel[] = ['COMMUNITY', 'EXPERT', 'OFFICIAL'];
const PAGE_SIZE = 10;

export default function VerifierDashboardPage() {
  const { t, date } = useI18n();
  const [page, setPage] = useState(0);
  const [result, setResult] = useState<PageResponse<Claim> | null>(null);
  const [error, setError] = useState<unknown>(null);
  const [notice, setNotice] = useState('');
  const [openId, setOpenId] = useState<number | null>(null);
  const [verdict, setVerdict] = useState<Verdict>('VERIFIED');
  const [level, setLevel] = useState<VerificationLevel>('EXPERT');
  const [rationale, setRationale] = useState('');
  const [sourceLinks, setSourceLinks] = useState('');
  const [busy, setBusy] = useState(false);

  const load = useCallback(async () => {
    setError(null);
    try {
      setResult(await verifierApi.queue(page, PAGE_SIZE));
    } catch (err) {
      setError(err);
      setResult(null);
    }
  }, [page]);

  useEffect(() => {
    void load();
  }, [load]);

  const startReview = async (claim: Claim) => {
    setError(null);
    try {
      await verifierApi.startReview(claim.id);
      await load();
    } catch (err) {
      setError(err);
    }
  };

  const submitVerdict = async (e: FormEvent, claim: Claim) => {
    e.preventDefault();
    setBusy(true);
    setError(null);
    try {
      await verifierApi.verdict(claim.id, {
        verdict,
        level,
        rationale: rationale.trim(),
        sourceLinks: sourceLinks
          .split('\n')
          .map((s) => s.trim())
          .filter(Boolean),
      });
      setOpenId(null);
      setRationale('');
      setSourceLinks('');
      setNotice(t('verifier.verdictSuccess'));
      await load();
    } catch (err) {
      setError(err);
    } finally {
      setBusy(false);
    }
  };

  return (
    <>
      <div className="d-flex justify-content-between align-items-center flex-wrap gap-3">
        <div>
          <span className="eyebrow">{t('verifier.eyebrow')}</span>
          <h1 className="h2 mt-2 mb-0">{t('verifier.title')}</h1>
        </div>
        <button type="button" className="btn btn-outline-secondary btn-sm" onClick={() => void load()}>
          {t('btn.refresh')}
        </button>
      </div>
      <p className="text-secondary mt-2">{t('verifier.intro')}</p>
      <ErrorAlert error={error} />
      {notice && <div className="alert alert-success py-2">{notice}</div>}

      {result === null && !error ? (
        <Loading />
      ) : result && result.content.length === 0 ? (
        <EmptyState message={t('verifier.queueEmpty')} />
      ) : (
        <>
          <div className="d-flex flex-column gap-3">
            {result?.content.map((claim) => (
              <article key={claim.id} className="card surface-card p-4">
                <div className="d-flex flex-wrap gap-2 align-items-center mb-1">
                  <ClaimStatusBadge status={claim.status} />
                  <span className="meta-line">
                    {t('common.submittedBy', { name: claim.submittedByName })} · {date(claim.createdAt)}
                  </span>
                </div>
                <h2 className="h5 mb-1">
                  <Link className="issue-card-title" to={`/claims/${claim.id}`}>{claim.title}</Link>
                </h2>
                <p className="text-secondary mb-2">{claim.statement}</p>
                <div className="d-flex flex-wrap gap-2">
                  <Link className="btn btn-sm btn-outline-secondary" to={`/claims/${claim.id}`}>
                    {t('verifier.viewClaim')}
                  </Link>
                  {claim.status === 'UNVERIFIED' && (
                    <button type="button" className="btn btn-sm btn-outline-primary" onClick={() => void startReview(claim)}>
                      {t('verifier.startReview')}
                    </button>
                  )}
                  {claim.status === 'UNDER_REVIEW' && (
                    <button
                      type="button"
                      className="btn btn-sm btn-primary"
                      onClick={() => setOpenId(openId === claim.id ? null : claim.id)}
                    >
                      {t('verifier.giveVerdict')}
                    </button>
                  )}
                </div>

                {openId === claim.id && (
                  <form onSubmit={(e) => void submitVerdict(e, claim)} className="border-top pt-3 mt-3">
                    <div className="row g-3">
                      <div className="col-md-4">
                        <label className="form-label" htmlFor={`v-verdict-${claim.id}`}>{t('verifier.verdict')}</label>
                        <select
                          id={`v-verdict-${claim.id}`}
                          className="form-select"
                          value={verdict}
                          onChange={(e) => setVerdict(e.target.value as Verdict)}
                        >
                          {VERDICTS.map((v) => (
                            <option key={v} value={v}>{t(`verdict.${v}`)}</option>
                          ))}
                        </select>
                      </div>
                      <div className="col-md-4">
                        <label className="form-label" htmlFor={`v-level-${claim.id}`}>{t('verifier.level')}</label>
                        <select
                          id={`v-level-${claim.id}`}
                          className="form-select"
                          value={level}
                          onChange={(e) => setLevel(e.target.value as VerificationLevel)}
                        >
                          {LEVELS.map((l) => (
                            <option key={l} value={l}>{t(`level.${l}`)}</option>
                          ))}
                        </select>
                      </div>
                      <div className="col-12">
                        <label className="form-label" htmlFor={`v-rationale-${claim.id}`}>{t('verifier.rationale')}</label>
                        <textarea
                          id={`v-rationale-${claim.id}`}
                          className="form-control"
                          rows={4}
                          required
                          minLength={10}
                          value={rationale}
                          onChange={(e) => setRationale(e.target.value)}
                        />
                        <div className="form-text">{t('verifier.rationaleHelp')}</div>
                      </div>
                      <div className="col-12">
                        <label className="form-label" htmlFor={`v-sources-${claim.id}`}>{t('verifier.sourceLinks')}</label>
                        <textarea
                          id={`v-sources-${claim.id}`}
                          className="form-control"
                          rows={3}
                          placeholder="https://"
                          value={sourceLinks}
                          onChange={(e) => setSourceLinks(e.target.value)}
                        />
                      </div>
                      <div className="col-12 d-flex gap-2">
                        <button type="submit" className="btn btn-primary btn-sm" disabled={busy}>
                          {busy ? t('btn.loading') : t('verifier.submitVerdict')}
                        </button>
                        <button type="button" className="btn btn-outline-secondary btn-sm" onClick={() => setOpenId(null)}>
                          {t('btn.cancel')}
                        </button>
                      </div>
                    </div>
                  </form>
                )}
              </article>
            ))}
          </div>
          {result && <Pagination page={page} totalPages={result.totalPages} onPage={setPage} />}
        </>
      )}
    </>
  );
}
