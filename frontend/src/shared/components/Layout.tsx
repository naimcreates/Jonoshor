import { useState } from 'react';
import { Link, NavLink, Outlet } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useI18n } from '../i18n';

/* Nav and footer markup follow the original static site (js/common.js):
   navy .site-nav bar, brand with logo, links on the right, navy footer.
   Phase 2 entries (claims, sources, verifier) use the same link style. */
export default function Layout() {
  const { t, toggleLang } = useI18n();
  const { user, logout, hasRole } = useAuth();
  const [open, setOpen] = useState(false);
  const close = () => setOpen(false);

  const linkClass = ({ isActive }: { isActive: boolean }) =>
    `nav-link${isActive ? ' active' : ''}`;

  return (
    <div className="d-flex flex-column min-vh-100">
      <nav className="navbar navbar-expand-lg navbar-dark site-nav">
        <div className="container">
          <Link className="navbar-brand d-flex align-items-center" to="/" onClick={close}>
            <img src="/jonoshor-icon.svg" alt="" className="brand-logo" />
            {t('nav.brand')}
          </Link>
          <button
            className="navbar-toggler"
            type="button"
            aria-label={t('nav.menu')}
            aria-expanded={open}
            onClick={() => setOpen((v) => !v)}
          >
            <span className="navbar-toggler-icon" />
          </button>
          <div className={`collapse navbar-collapse${open ? ' show' : ''}`}>
            <ul className="navbar-nav ms-auto align-items-lg-center gap-lg-2">
              <li className="nav-item">
                <NavLink className={linkClass} to="/" end onClick={close}>{t('nav.home')}</NavLink>
              </li>
              <li className="nav-item">
                <NavLink className={linkClass} to="/claims" onClick={close}>{t('nav.claims')}</NavLink>
              </li>
              <li className="nav-item">
                <NavLink className={linkClass} to="/sources" onClick={close}>{t('nav.sources')}</NavLink>
              </li>
              {user ? (
                <>
                  <li className="nav-item nav-link text-white-50">{user.name}</li>
                  <li className="nav-item">
                    <NavLink className={linkClass} to="/my-issues" onClick={close}>{t('nav.myIssues')}</NavLink>
                  </li>
                  <li className="nav-item">
                    <NavLink className={linkClass} to="/my-claims" onClick={close}>{t('nav.myClaims')}</NavLink>
                  </li>
                  <li className="nav-item">
                    <NavLink className={linkClass} to="/submit" onClick={close}>{t('nav.submit')}</NavLink>
                  </li>
                  {hasRole('VERIFIER', 'ADMIN') && (
                    <li className="nav-item">
                      <NavLink className={linkClass} to="/verifier" onClick={close}>{t('nav.verifier')}</NavLink>
                    </li>
                  )}
                  {hasRole('ADMIN') && (
                    <li className="nav-item">
                      <NavLink className={linkClass} to="/admin" onClick={close}>{t('nav.admin')}</NavLink>
                    </li>
                  )}
                  <li className="nav-item">
                    <button
                      type="button"
                      className="btn btn-sm btn-outline-light ms-lg-2"
                      onClick={() => { close(); logout(); }}
                    >
                      {t('nav.logout')}
                    </button>
                  </li>
                </>
              ) : (
                <>
                  <li className="nav-item">
                    <NavLink className={linkClass} to="/login" onClick={close}>{t('nav.login')}</NavLink>
                  </li>
                  <li className="nav-item">
                    <Link className="btn btn-sm btn-light ms-lg-2 text-dark" to="/register" onClick={close}>
                      {t('nav.register')}
                    </Link>
                  </li>
                </>
              )}
              <li className="nav-item ms-lg-2">
                <button
                  type="button"
                  className="btn btn-sm btn-outline-light"
                  aria-label={t('nav.switchLanguage')}
                  onClick={toggleLang}
                >
                  {t('nav.languageButton')}
                </button>
              </li>
            </ul>
          </div>
        </div>
      </nav>

      <main className="container py-4 py-lg-5 flex-grow-1">
        <Outlet />
      </main>

      <footer className="site-footer py-4">
        <div className="container small">{t('home.footer')}</div>
      </footer>
    </div>
  );
}
