import { useCallback, useEffect, useState } from 'react';
import type { FormEvent } from 'react';
import { Link } from 'react-router-dom';
import { evidenceApi } from '../api';
import { useAuth } from '../context/AuthContext';
import { useI18n } from '../i18n';
import type { Evidence } from '../types';
import { fmtBytes } from '../utils/format';
import { EmptyState, ErrorAlert, Loading } from './States';

interface Props {
  claimId?: number;
  issueId?: number;
}

/** Evidence list + upload, shared by issue and claim detail pages. */
export default function EvidenceSection({ claimId, issueId }: Props) {
  const { t, lang, date } = useI18n();
  const { user, hasRole } = useAuth();
  const [items, setItems] = useState<Evidence[] | null>(null);
  const [error, setError] = useState<unknown>(null);
  const [file, setFile] = useState<File | null>(null);
  const [description, setDescription] = useState('');
  const [busy, setBusy] = useState(false);
  const [notice, setNotice] = useState('');

  const load = useCallback(async () => {
    try {
      setItems(await evidenceApi.list({ claimId, issueId }));
    } catch (err) {
      setError(err);
      setItems([]);
    }
  }, [claimId, issueId]);

  useEffect(() => {
    void load();
  }, [load]);

  const upload = async (e: FormEvent) => {
    e.preventDefault();
    if (!file) return;
    setBusy(true);
    setError(null);
    setNotice('');
    try {
      await evidenceApi.upload(file, { claimId, issueId, description: description.trim() || undefined });
      setFile(null);
      setDescription('');
      setNotice(t('evidence.uploadSuccess'));
      await load();
    } catch (err) {
      setError(err);
    } finally {
      setBusy(false);
    }
  };

  const remove = async (id: number) => {
    setError(null);
    try {
      await evidenceApi.remove(id);
      await load();
    } catch (err) {
      setError(err);
    }
  };

  return (
    <section className="card surface-card p-4 mt-4">
      <h2 className="h3 mb-3">{t('evidence.title')}</h2>
      <ErrorAlert error={error} />
      {notice && <div className="alert alert-success py-2">{notice}</div>}

      {items === null ? (
        <Loading />
      ) : items.length === 0 ? (
        <EmptyState message={t('evidence.empty')} />
      ) : (
        <ul className="list-group list-group-flush mb-3">
          {items.map((item) => (
            <li key={item.id} className="list-group-item px-0 d-flex flex-wrap gap-2 align-items-start">
              <div className="flex-grow-1" style={{ minWidth: '220px' }}>
                <a href={evidenceApi.downloadUrl(item.id)}>{item.fileName}</a>
                <div className="text-secondary small">
                  {fmtBytes(item.sizeBytes, lang)} · {t('evidence.uploadedBy', { name: item.uploadedByName })} · {date(item.createdAt)}
                </div>
                {item.description && <div className="small mt-1">{item.description}</div>}
              </div>
              <a className="btn btn-sm btn-outline-secondary" href={evidenceApi.downloadUrl(item.id)}>
                {t('evidence.download')}
              </a>
              {user && (hasRole('ADMIN') || item.uploadedById === user.id) && (
                <button type="button" className="btn btn-sm btn-outline-danger" onClick={() => void remove(item.id)}>
                  {t('btn.delete')}
                </button>
              )}
            </li>
          ))}
        </ul>
      )}

      {user ? (
        <form onSubmit={upload} className="border-top pt-3">
          <h3 className="h6">{t('evidence.upload')}</h3>
          <div className="row g-3">
            <div className="col-md-5">
              <label className="form-label" htmlFor="evidence-file">{t('evidence.file')}</label>
              <input
                id="evidence-file"
                type="file"
                className="form-control"
                accept=".jpg,.jpeg,.png,.webp,.gif,.pdf,.doc,.docx,.txt"
                required
                onChange={(e) => setFile(e.target.files?.[0] ?? null)}
              />
              <div className="form-text">{t('evidence.fileHelp')}</div>
            </div>
            <div className="col-md-5">
              <label className="form-label" htmlFor="evidence-desc">{t('evidence.description')}</label>
              <input
                id="evidence-desc"
                type="text"
                className="form-control"
                value={description}
                onChange={(e) => setDescription(e.target.value)}
              />
            </div>
            <div className="col-md-2 d-flex align-items-end">
              <button type="submit" className="btn btn-primary w-100" disabled={busy || !file}>
                {busy ? t('btn.loading') : t('evidence.upload')}
              </button>
            </div>
          </div>
        </form>
      ) : (
        <p className="mb-0">
          <Link to="/login">{t('evidence.loginToUpload')}</Link>
        </p>
      )}
    </section>
  );
}
