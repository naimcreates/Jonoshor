import { useState } from 'react';
import type { FormEvent } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../../shared/context/AuthContext';
import { useI18n } from '../../shared/i18n';
import { ErrorAlert } from '../../shared/components/States';

export default function LoginPage() {
  const { t } = useI18n();
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<unknown>(null);

  const submit = async (e: FormEvent) => {
    e.preventDefault();
    setBusy(true);
    setError(null);
    try {
      await login(email.trim(), password);
      const from = (location.state as { from?: string } | null)?.from;
      navigate(from || '/my-issues', { replace: true });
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
          <h1 className="h2 mt-2">{t('auth.loginTitle')}</h1>
          <p className="text-secondary">{t('auth.loginIntro')}</p>
        <ErrorAlert error={error} />
        <form onSubmit={submit}>
          <div className="mb-3">
            <label className="form-label" htmlFor="login-email">{t('auth.email')}</label>
            <input
              id="login-email"
              type="email"
              className="form-control"
              required
              autoComplete="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
            />
          </div>
          <div className="mb-3">
            <label className="form-label" htmlFor="login-password">{t('auth.password')}</label>
            <input
              id="login-password"
              type="password"
              className="form-control"
              required
              autoComplete="current-password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
            />
          </div>
          <button type="submit" className="btn btn-primary w-100" disabled={busy}>
            {busy ? t('btn.loading') : t('auth.login')}
          </button>
        </form>
        <p className="mt-3 mb-0 text-secondary">
          {t('auth.newHere')} <Link to="/register">{t('auth.createAccount')}</Link>
          </p>
        </div>
      </section>
    </div>
  );
}
