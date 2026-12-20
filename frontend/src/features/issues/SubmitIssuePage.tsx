import { useEffect, useState } from 'react';
import type { FormEvent } from 'react';
import { Link } from 'react-router-dom';
import { issuesApi, metaApi } from '../../shared/api';
import { ErrorAlert } from '../../shared/components/States';
import { useI18n } from '../../shared/i18n';
import type { DistrictOption, IssueRequest } from '../../shared/types';

const TYPES = ['CORRUPTION', 'CRIME', 'FAKE_NEWS', 'PUBLIC_SERVICE'];

export default function SubmitIssuePage() {
  const { t, lang } = useI18n();
  const [districts, setDistricts] = useState<DistrictOption[]>([]);
  const [form, setForm] = useState<Record<string, string>>({ type: '', district: '' });
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<unknown>(null);
  const [done, setDone] = useState(false);

  useEffect(() => {
    metaApi.districts().then(setDistricts).catch(() => setDistricts([]));
  }, []);

  const set = (key: string) => (e: { target: { value: string } }) =>
    setForm((f) => ({ ...f, [key]: e.target.value }));

  const submit = async (e: FormEvent) => {
    e.preventDefault();
    setBusy(true);
    setError(null);
    const request: IssueRequest = {
      type: form.type,
      title: form.title?.trim() ?? '',
      description: form.description?.trim() ?? '',
      district: form.district,
      sourceLink: form.sourceLink?.trim() || undefined,
    };
    // Category-specific fields, only for the chosen type.
    if (form.type === 'CORRUPTION') {
      if (form.estimatedAmountBdt) request.estimatedAmountBdt = Number(form.estimatedAmountBdt);
      request.accusedOrganization = form.accusedOrganization?.trim() || undefined;
    }
    if (form.type === 'CRIME') {
      request.crimeType = form.crimeType?.trim() || undefined;
      request.policeCaseNumber = form.policeCaseNumber?.trim() || undefined;
    }
    if (form.type === 'FAKE_NEWS') {
      request.claimText = form.claimText?.trim() || undefined;
      request.spreadPlatform = form.spreadPlatform?.trim() || undefined;
    }
    if (form.type === 'PUBLIC_SERVICE') {
      request.affectedAuthority = form.affectedAuthority?.trim() || undefined;
      if (form.affectedPeopleCount) request.affectedPeopleCount = Number(form.affectedPeopleCount);
    }
    try {
      await issuesApi.create(request);
      setDone(true);
    } catch (err) {
      setError(err);
    } finally {
      setBusy(false);
    }
  };

  if (done) {
    return (
      <div className="narrow-page">
        <div className="alert alert-success">{t('submit.success')}</div>
        <Link className="btn btn-primary" to="/my-issues">{t('nav.myIssues')}</Link>
      </div>
    );
  }

  return (
    <div className="narrow-page">
      <div className="card surface-card">
        <div className="card-body p-4 p-lg-5">
          <span className="eyebrow">{t('submit.eyebrow')}</span>
          <h1 className="h2 mt-2">{t('submit.title')}</h1>
          <p className="text-secondary">{t('submit.intro')}</p>
          <ErrorAlert error={error} />
          <form onSubmit={submit} noValidate>
        <div className="row g-3">
          <div className="col-md-6">
            <label className="form-label" htmlFor="s-type">{t('submit.type')}</label>
            <select id="s-type" className="form-select" required value={form.type} onChange={set('type')}>
              <option value="">{t('submit.typePlaceholder')}</option>
              {TYPES.map((s) => (
                <option key={s} value={s}>{t(`type.${s}`)}</option>
              ))}
            </select>
          </div>
          <div className="col-md-6">
            <label className="form-label" htmlFor="s-district">{t('submit.district')}</label>
            <select id="s-district" className="form-select" required value={form.district} onChange={set('district')}>
              <option value="">{t('submit.districtPlaceholder')}</option>
              {districts.map((d) => (
                <option key={d.value} value={d.value}>{lang === 'bn' ? d.bn : d.en}</option>
              ))}
            </select>
          </div>
          <div className="col-12">
            <label className="form-label" htmlFor="s-title">{t('submit.titleLabel')}</label>
            <input id="s-title" type="text" className="form-control" required minLength={10} maxLength={200}
              value={form.title ?? ''} onChange={set('title')} />
            <div className="form-text">{t('submit.titleHelp')}</div>
          </div>
          <div className="col-12">
            <label className="form-label" htmlFor="s-desc">{t('submit.description')}</label>
            <textarea id="s-desc" className="form-control" rows={6} required minLength={50}
              value={form.description ?? ''} onChange={set('description')} />
            <div className="form-text">{t('submit.descriptionHelp')}</div>
          </div>

          {form.type === 'CORRUPTION' && (
            <>
              <div className="col-md-6">
                <label className="form-label" htmlFor="s-amount">{t('submit.amount')}</label>
                <input id="s-amount" type="number" min="0" className="form-control"
                  value={form.estimatedAmountBdt ?? ''} onChange={set('estimatedAmountBdt')} />
              </div>
              <div className="col-md-6">
                <label className="form-label" htmlFor="s-org">{t('submit.organization')}</label>
                <input id="s-org" type="text" className="form-control"
                  value={form.accusedOrganization ?? ''} onChange={set('accusedOrganization')} />
              </div>
            </>
          )}
          {form.type === 'CRIME' && (
            <>
              <div className="col-md-6">
                <label className="form-label" htmlFor="s-crime">{t('submit.crimeType')}</label>
                <input id="s-crime" type="text" className="form-control"
                  value={form.crimeType ?? ''} onChange={set('crimeType')} />
              </div>
              <div className="col-md-6">
                <label className="form-label" htmlFor="s-case">{t('submit.policeCaseNumber')}</label>
                <input id="s-case" type="text" className="form-control"
                  value={form.policeCaseNumber ?? ''} onChange={set('policeCaseNumber')} />
              </div>
            </>
          )}
          {form.type === 'FAKE_NEWS' && (
            <>
              <div className="col-12">
                <label className="form-label" htmlFor="s-claim">{t('submit.claimText')}</label>
                <textarea id="s-claim" className="form-control" rows={3}
                  value={form.claimText ?? ''} onChange={set('claimText')} />
              </div>
              <div className="col-md-6">
                <label className="form-label" htmlFor="s-platform">{t('submit.spreadPlatform')}</label>
                <input id="s-platform" type="text" className="form-control"
                  value={form.spreadPlatform ?? ''} onChange={set('spreadPlatform')} />
              </div>
            </>
          )}
          {form.type === 'PUBLIC_SERVICE' && (
            <>
              <div className="col-md-6">
                <label className="form-label" htmlFor="s-authority">{t('submit.authority')}</label>
                <input id="s-authority" type="text" className="form-control"
                  value={form.affectedAuthority ?? ''} onChange={set('affectedAuthority')} />
              </div>
              <div className="col-md-6">
                <label className="form-label" htmlFor="s-people">{t('submit.affectedPeople')}</label>
                <input id="s-people" type="number" min="0" className="form-control"
                  value={form.affectedPeopleCount ?? ''} onChange={set('affectedPeopleCount')} />
              </div>
            </>
          )}

          <div className="col-12">
            <label className="form-label" htmlFor="s-source">{t('submit.source')}</label>
            <input id="s-source" type="url" className="form-control" placeholder="https://"
              value={form.sourceLink ?? ''} onChange={set('sourceLink')} />
          </div>
          <div className="col-12">
            <button type="submit" className="btn btn-primary" disabled={busy}>
              {busy ? t('btn.loading') : t('submit.submit')}
            </button>
          </div>
        </div>
          </form>
        </div>
      </div>
    </div>
  );
}
