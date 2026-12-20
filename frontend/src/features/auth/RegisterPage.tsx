import { useState } from 'react';
import type { FormEvent } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../../shared/context/AuthContext';
import { useI18n } from '../../shared/i18n';
import { ErrorAlert } from '../../shared/components/States';

export default function RegisterPage() {
  const { t } = useI18n();
  const { register } = useAuth();
  const navigate = useNavigate();
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<unknown>(null);

  const submit = async (e: FormEvent) => {
    e.preventDefault();
    setBusy(true);
    setError(null);
    try {
      await register(name.trim(), email.trim(), password);
      navigate('/my-issues', { replace: true });
    } catch (err) {
      setError(err);
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="narrow-page">
      <section className="card surface-card">
        <div className="card-body p-4 p-lg-5">
          <span className="eyebrow">{t('auth.account')}</span>
          <h1 className="h2 mt-2">{t('auth.registerTitle')}</h1>
          <p className="text-secondary">{t('auth.registerIntro')}</p>
        <ErrorAlert error={error} />
        <form onSubmit={submit}>
          <div className="mb-3">
            <label className="form-label" htmlFor="reg-name">{t('auth.name')}</label>
            <input
              id="reg-name"
              type="text"
              className="form-control"
              required
              autoComplete="name"
              value={name}
              onChange={(e) => setName(e.target.value)}
            />
          </div>
          <div className="mb-3">
            <label className="form-label" htmlFor="reg-email">{t('auth.email')}</label>
            <input
              id="reg-email"
              type="email"
              className="form-control"
              required
              autoComplete="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
            />
          </div>
          <div className="mb-3">
            <label className="form-label" htmlFor="reg-password">{t('auth.password')}</label>
            <input
              id="reg-password"
              type="password"
              className="form-control"
              required
              minLength={8}
              autoComplete="new-password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
            />
            <div className="form-text">{t('auth.passwordHint')}</div>
          </div>
          <button type="submit" className="btn btn-primary w-100" disabled={busy}>
            {busy ? t('btn.loading') : t('auth.register')}
          </button>
        </form>
        <p className="mt-3 mb-0 text-secondary">
          {t('auth.alreadyRegistered')} <Link to="/login">{t('auth.loginLink')}</Link>
          </p>
        </div>
      </section>
    </div>
  );
}
