import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { claimsApi } from '../../shared/api';
import { EmptyState, ErrorAlert, Loading } from '../../shared/components/States';
import { useI18n } from '../../shared/i18n';
import type { Claim } from '../../shared/types';
import ClaimCard from './ClaimCard';

export default function MyClaimsPage() {
  const { t } = useI18n();
  const [claims, setClaims] = useState<Claim[] | null>(null);
  const [error, setError] = useState<unknown>(null);

  useEffect(() => {
    claimsApi.my().then(setClaims).catch((err) => {
      setError(err);
      setClaims([]);
    });
  }, []);

  return (
    <>
      <div className="d-flex justify-content-between align-items-center flex-wrap gap-3 mb-4">
        <div>
          <span className="eyebrow">{t('my.eyebrow')}</span>
          <h1 className="h2 mt-2 mb-0">{t('my.claimsTitle')}</h1>
        </div>
        <Link className="btn btn-primary" to="/claims/submit">{t('my.newClaim')}</Link>
      </div>
      <ErrorAlert error={error} />
      {claims === null ? (
        <Loading />
      ) : claims.length === 0 ? (
        <EmptyState message={t('my.claimsEmpty')} />
      ) : (
        <div className="row g-3">
          {claims.map((claim) => (
            <div className="col-12 col-md-6 col-xl-4" key={claim.id}>
              <ClaimCard claim={claim} />
            </div>
          ))}
        </div>
      )}
    </>
  );
}
