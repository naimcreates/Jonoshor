import { useCallback, useEffect, useState } from 'react';
import type { FormEvent } from 'react';
import { Link } from 'react-router-dom';
import { claimsApi } from '../../shared/api';
import Pagination from '../../shared/components/Pagination';
import { EmptyState, ErrorAlert, Loading } from '../../shared/components/States';
import { useI18n } from '../../shared/i18n';
import type { Claim, PageResponse } from '../../shared/types';
import ClaimCard from './ClaimCard';

const STATUSES = ['UNVERIFIED', 'UNDER_REVIEW', 'VERIFIED', 'FALSE', 'MISLEADING'];
const PAGE_SIZE = 9;

export default function ClaimsPage() {
  const { t, num } = useI18n();
  const [keyword, setKeyword] = useState('');
  const [status, setStatus] = useState('');
  const [applied, setApplied] = useState({ keyword: '', status: '' });
  const [page, setPage] = useState(0);
  const [result, setResult] = useState<PageResponse<Claim> | null>(null);
  const [error, setError] = useState<unknown>(null);

  const load = useCallback(async () => {
    setError(null);
    try {
      setResult(await claimsApi.list({ ...applied, page, size: PAGE_SIZE }));
    } catch (err) {
      setError(err);
      setResult(null);
    }
  }, [applied, page]);

  useEffect(() => {
    void load();
  }, [load]);

  const search = (e: FormEvent) => {
    e.preventDefault();
    setPage(0);
    setApplied({ keyword: keyword.trim(), status });
  };

  const clear = () => {
    setKeyword('');
    setStatus('');
    setPage(0);
    setApplied({ keyword: '', status: '' });
  };

  return (
    <>
      <div className="d-flex justify-content-between align-items-center flex-wrap gap-3">
        <div>
          <span className="eyebrow">{t('claims.eyebrow')}</span>
          <h1 className="h2 mt-2 mb-0">{t('claims.title')}</h1>
        </div>
        <Link className="btn btn-primary" to="/claims/submit">{t('claims.submit')}</Link>
      </div>
      <p className="text-secondary mt-2">{t('claims.intro')}</p>

      <section className="card surface-card p-4 mb-4">
        <form onSubmit={search} className="row g-3">
          <div className="col-md-6">
            <label className="form-label" htmlFor="c-keyword">{t('claims.search')}</label>
            <input
              id="c-keyword"
              type="search"
              className="form-control"
              placeholder={t('claims.searchPlaceholder')}
              value={keyword}
              onChange={(e) => setKeyword(e.target.value)}
            />
          </div>
          <div className="col-md-3">
            <label className="form-label" htmlFor="c-status">{t('filter.status')}</label>
            <select id="c-status" className="form-select" value={status} onChange={(e) => setStatus(e.target.value)}>
              <option value="">{t('claims.allStatuses')}</option>
              {STATUSES.map((s) => (
                <option key={s} value={s}>{t(`claimStatus.${s}`)}</option>
              ))}
            </select>
          </div>
          <div className="col-md-3 d-flex align-items-end gap-2">
            <button type="submit" className="btn btn-primary">{t('btn.search')}</button>
            <button type="button" className="btn btn-outline-secondary" onClick={clear}>{t('btn.clear')}</button>
          </div>
        </form>
      </section>

      {result && (
        <p className="text-secondary">{t('claims.resultCount', { n: num(result.totalElements) })}</p>
      )}
      <ErrorAlert error={error} />
      {result === null && !error ? (
        <Loading />
      ) : result && result.content.length === 0 ? (
        <EmptyState message={t('claims.empty')} />
      ) : (
        <>
          <div className="row g-3">
            {result?.content.map((claim) => (
              <div className="col-12 col-md-6 col-xl-4" key={claim.id}>
                <ClaimCard claim={claim} />
              </div>
            ))}
          </div>
          {result && <Pagination page={page} totalPages={result.totalPages} onPage={setPage} />}
        </>
      )}
    </>
  );
}
