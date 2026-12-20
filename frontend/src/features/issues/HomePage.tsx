import { useCallback, useEffect, useState } from 'react';
import type { FormEvent } from 'react';
import { Link } from 'react-router-dom';
import { issuesApi, metaApi } from '../../shared/api';
import Pagination from '../../shared/components/Pagination';
import { EmptyState, ErrorAlert, Loading } from '../../shared/components/States';
import { useI18n } from '../../shared/i18n';
import type { DistrictOption, Issue, PageResponse } from '../../shared/types';
import IssueCard from './IssueCard';

const STATUSES = ['REPORTED', 'UNDER_INVESTIGATION', 'IN_COURT', 'RESOLVED', 'STALLED'];
const TYPES = ['CORRUPTION', 'CRIME', 'FAKE_NEWS', 'PUBLIC_SERVICE'];
const PAGE_SIZE = 9;

export default function HomePage() {
  const { t, lang, num } = useI18n();
  const [districts, setDistricts] = useState<DistrictOption[]>([]);
  const [keyword, setKeyword] = useState('');
  const [district, setDistrict] = useState('');
  const [status, setStatus] = useState('');
  const [type, setType] = useState('');
  const [sort, setSort] = useState('newest');
  const [applied, setApplied] = useState({ keyword: '', district: '', status: '', type: '', sort: 'newest' });
  const [page, setPage] = useState(0);
  const [result, setResult] = useState<PageResponse<Issue> | null>(null);
  const [error, setError] = useState<unknown>(null);

  useEffect(() => {
    metaApi.districts().then(setDistricts).catch(() => setDistricts([]));
  }, []);

  const load = useCallback(async () => {
    setError(null);
    try {
      setResult(await issuesApi.list({ ...applied, page, size: PAGE_SIZE }));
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
    setApplied({ keyword: keyword.trim(), district, status, type, sort });
  };

  const clear = () => {
    setKeyword('');
    setDistrict('');
    setStatus('');
    setType('');
    setSort('newest');
    setPage(0);
    setApplied({ keyword: '', district: '', status: '', type: '', sort: 'newest' });
  };

  return (
    <>
      <section className="hero-panel p-4 p-lg-5 mb-4">
        <div className="row align-items-center g-4">
          <div className="col-lg-8">
            <span className="eyebrow">{t('home.eyebrow')}</span>
            <h1 className="display-5 fw-bold mt-2">{t('home.title')}</h1>
            <p className="lead mb-0">{t('home.intro')}</p>
          </div>
          <div className="col-lg-4 text-lg-end">
            <Link className="btn btn-light btn-lg" to="/submit">{t('home.submit')}</Link>
            <Link className="btn btn-outline-light btn-lg ms-2 mt-2 mt-lg-0" to="/claims/submit">{t('claims.submit')}</Link>
          </div>
        </div>
      </section>

      <section className="card surface-card mb-4" aria-labelledby="search-heading">
        <div className="card-body p-3 p-lg-4">
        <h2 id="search-heading" className="h4 mb-3">{t('home.searchTitle')}</h2>
        <form onSubmit={search} className="row g-3">
          <div className="col-12 col-lg-4">
            <label className="form-label" htmlFor="f-keyword">{t('home.keyword')}</label>
            <input
              id="f-keyword"
              type="search"
              className="form-control"
              placeholder={t('home.keywordPlaceholder')}
              value={keyword}
              onChange={(e) => setKeyword(e.target.value)}
            />
          </div>
          <div className="col-6 col-lg-2">
            <label className="form-label" htmlFor="f-district">{t('home.district')}</label>
            <select id="f-district" className="form-select" value={district} onChange={(e) => setDistrict(e.target.value)}>
              <option value="">{t('home.allDistricts')}</option>
              {districts.map((d) => (
                <option key={d.value} value={d.value}>{lang === 'bn' ? d.bn : d.en}</option>
              ))}
            </select>
          </div>
          <div className="col-6 col-lg-2">
            <label className="form-label" htmlFor="f-status">{t('filter.status')}</label>
            <select id="f-status" className="form-select" value={status} onChange={(e) => setStatus(e.target.value)}>
              <option value="">{t('filter.allStatuses')}</option>
              {STATUSES.map((s) => (
                <option key={s} value={s}>{t(`status.${s}`)}</option>
              ))}
            </select>
          </div>
          <div className="col-6 col-lg-2">
            <label className="form-label" htmlFor="f-type">{t('filter.type')}</label>
            <select id="f-type" className="form-select" value={type} onChange={(e) => setType(e.target.value)}>
              <option value="">{t('filter.allTypes')}</option>
              {TYPES.map((s) => (
                <option key={s} value={s}>{t(`type.${s}`)}</option>
              ))}
            </select>
          </div>
          <div className="col-6 col-lg-2">
            <label className="form-label" htmlFor="f-sort">{t('filter.sort')}</label>
            <select id="f-sort" className="form-select" value={sort} onChange={(e) => setSort(e.target.value)}>
              <option value="newest">{t('filter.newest')}</option>
              <option value="oldest">{t('filter.oldest')}</option>
              <option value="longestUnresolved">{t('filter.longestUnresolved')}</option>
            </select>
          </div>
          <div className="col-12">
            <button type="submit" className="btn btn-primary">{t('btn.search')}</button>
            <button type="button" className="btn btn-outline-secondary ms-2" onClick={clear}>{t('btn.clear')}</button>
          </div>
        </form>
        </div>
      </section>

      <div className="d-flex justify-content-between align-items-center mb-3">
        <h2 className="h3 mb-0">{t('home.resultsTitle')}</h2>
        {result && <span className="text-secondary small">{t('home.resultCount', { n: num(result.totalElements) })}</span>}
      </div>
      <ErrorAlert error={error} />
      {result === null && !error ? (
        <Loading />
      ) : result && result.content.length === 0 ? (
        <EmptyState message={t('home.empty')} />
      ) : (
        <>
          <div className="row g-3">
            {result?.content.map((issue) => (
              <div className="col-12 col-md-6 col-xl-4" key={issue.id}>
                <IssueCard issue={issue} />
              </div>
            ))}
          </div>
          {result && <Pagination page={page} totalPages={result.totalPages} onPage={setPage} />}
        </>
      )}
    </>
  );
}
