import { useCallback, useEffect, useState } from 'react';
import type { FormEvent } from 'react';
import { Link } from 'react-router-dom';
import { sourcesApi } from '../../shared/api';
import { EmptyState, ErrorAlert, Loading } from '../../shared/components/States';
import { useAuth } from '../../shared/context/AuthContext';
import { useI18n } from '../../shared/i18n';
import type { Source, SourceType } from '../../shared/types';
import { safeUrl } from '../../shared/utils/format';

const TYPES: SourceType[] = ['NEWS', 'GOVERNMENT', 'SOCIAL', 'OTHER'];

function scoreClass(score: number): string {
  if (score < 40) return 'score-bar low';
  if (score < 70) return 'score-bar mid';
  return 'score-bar';
}

export default function SourcesPage() {
  const { t, num } = useI18n();
  const { user } = useAuth();
  const [sources, setSources] = useState<Source[] | null>(null);
  const [error, setError] = useState<unknown>(null);
  const [notice, setNotice] = useState('');
  const [name, setName] = useState('');
  const [url, setUrl] = useState('');
  const [type, setType] = useState<SourceType>('NEWS');
  const [busy, setBusy] = useState(false);

  const load = useCallback(async () => {
    try {
      setSources(await sourcesApi.list());
    } catch (err) {
      setError(err);
      setSources([]);
    }
  }, []);

  useEffect(() => {
    void load();
  }, [load]);

  const add = async (e: FormEvent) => {
    e.preventDefault();
    setBusy(true);
    setError(null);
    try {
      await sourcesApi.create({ name: name.trim(), url: url.trim(), type });
      setName('');
      setUrl('');
      setNotice(t('sources.addSuccess'));
      await load();
    } catch (err) {
      setError(err);
    } finally {
      setBusy(false);
    }
  };

  return (
    <>
      <span className="eyebrow">{t('sources.eyebrow')}</span>
      <h1 className="h2 mt-2">{t('sources.title')}</h1>
      <p className="text-secondary">{t('sources.intro')}</p>
      <ErrorAlert error={error} />
      {notice && <div className="alert alert-success py-2">{notice}</div>}

      {sources === null ? (
        <Loading />
      ) : sources.length === 0 ? (
        <EmptyState message={t('sources.empty')} />
      ) : (
        <div className="card surface-card p-4 mb-4">
          <div className="table-responsive">
            <table className="table align-middle mb-0">
              <thead>
                <tr>
                  <th scope="col">{t('sources.name')}</th>
                  <th scope="col">{t('sources.type')}</th>
                  <th scope="col" style={{ minWidth: '190px' }}>{t('sources.score')}</th>
                </tr>
              </thead>
              <tbody>
                {sources.map((source) => {
                  const link = safeUrl(source.url);
                  return (
                    <tr key={source.id}>
                      <td>
                        <div className="fw-semibold">{source.name}</div>
                        {link ? (
                          <a className="small" href={link} target="_blank" rel="noreferrer">{source.url}</a>
                        ) : (
                          <span className="small text-secondary">{source.url}</span>
                        )}
                      </td>
                      <td>{t(`sourceType.${source.type}`)}</td>
                      <td>
                        <div className="d-flex align-items-center gap-2">
                          <div className={scoreClass(source.reliabilityScore)} style={{ flex: 1 }}>
                            <div style={{ width: `${Math.max(0, Math.min(100, source.reliabilityScore))}%` }} />
                          </div>
                          <span className="fw-semibold">{num(source.reliabilityScore)}</span>
                        </div>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {user ? (
        <section className="card surface-card p-4">
          <h2 className="h4">{t('sources.addTitle')}</h2>
          <form onSubmit={add} className="row g-3">
            <div className="col-md-4">
              <label className="form-label" htmlFor="src-name">{t('sources.name')}</label>
              <input id="src-name" type="text" className="form-control" required
                value={name} onChange={(e) => setName(e.target.value)} />
            </div>
            <div className="col-md-5">
              <label className="form-label" htmlFor="src-url">{t('sources.url')}</label>
              <input id="src-url" type="url" className="form-control" required placeholder="https://"
                value={url} onChange={(e) => setUrl(e.target.value)} />
            </div>
            <div className="col-md-3">
              <label className="form-label" htmlFor="src-type">{t('sources.type')}</label>
              <select id="src-type" className="form-select" value={type}
                onChange={(e) => setType(e.target.value as SourceType)}>
                {TYPES.map((s) => (
                  <option key={s} value={s}>{t(`sourceType.${s}`)}</option>
                ))}
              </select>
            </div>
            <div className="col-12">
              <button type="submit" className="btn btn-primary" disabled={busy}>
                {busy ? t('btn.loading') : t('sources.add')}
              </button>
            </div>
          </form>
        </section>
      ) : (
        <p>
          <Link to="/login">{t('common.loginRequired')}</Link>
        </p>
      )}
    </>
  );
}
