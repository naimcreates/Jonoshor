import type { ReactNode } from 'react';
import { Navigate, Route, Routes, useLocation } from 'react-router-dom';
import Layout from './shared/components/Layout';
import { Loading } from './shared/components/States';
import { useAuth } from './shared/context/AuthContext';
import type { Role } from './shared/types';

import HomePage from './features/issues/HomePage';
import IssueDetailsPage from './features/issues/IssueDetailsPage';
import SubmitIssuePage from './features/issues/SubmitIssuePage';
import MyIssuesPage from './features/issues/MyIssuesPage';
import ClaimsPage from './features/claims/ClaimsPage';
import ClaimDetailsPage from './features/claims/ClaimDetailsPage';
import SubmitClaimPage from './features/claims/SubmitClaimPage';
import MyClaimsPage from './features/claims/MyClaimsPage';
import VerifierDashboardPage from './features/verification/VerifierDashboardPage';
import AdminPage from './features/admin/AdminPage';
import SourcesPage from './features/sources/SourcesPage';
import LoginPage from './features/auth/LoginPage';
import RegisterPage from './features/auth/RegisterPage';

/**
 * All routes live in this one file.
 *
 * Teammates adding Phase 3 / Phase 4 pages:
 *   1. Create your page under src/features/<your-feature>/YourPage.tsx
 *   2. Import it above, next to the other feature imports.
 *   3. Add one <Route> line in the marked section below.
 * Wrap pages that need login in <RequireAuth>, and role-only pages in
 * <RequireRole roles={[...]}>.
 */

function RequireAuth({ children }: { children: ReactNode }) {
  const { user, loading } = useAuth();
  const location = useLocation();
  if (loading) return <Loading />;
  if (!user) return <Navigate to="/login" replace state={{ from: location.pathname }} />;
  return <>{children}</>;
}

function RequireRole({ roles, children }: { roles: Role[]; children: ReactNode }) {
  const { user, loading, hasRole } = useAuth();
  const location = useLocation();
  if (loading) return <Loading />;
  if (!user) return <Navigate to="/login" replace state={{ from: location.pathname }} />;
  if (!hasRole(...roles)) return <Navigate to="/" replace />;
  return <>{children}</>;
}

export default function AppRoutes() {
  return (
    <Routes>
      <Route element={<Layout />}>
        {/* Public */}
        <Route index element={<HomePage />} />
        <Route path="issues/:id" element={<IssueDetailsPage />} />
        <Route path="claims" element={<ClaimsPage />} />
        <Route path="claims/:id" element={<ClaimDetailsPage />} />
        <Route path="sources" element={<SourcesPage />} />
        <Route path="login" element={<LoginPage />} />
        <Route path="register" element={<RegisterPage />} />

        {/* Logged-in users */}
        <Route path="submit" element={<RequireAuth><SubmitIssuePage /></RequireAuth>} />
        <Route path="my-issues" element={<RequireAuth><MyIssuesPage /></RequireAuth>} />
        <Route path="claims/submit" element={<RequireAuth><SubmitClaimPage /></RequireAuth>} />
        <Route path="my-claims" element={<RequireAuth><MyClaimsPage /></RequireAuth>} />

        {/* Verifier / admin */}
        <Route
          path="verifier"
          element={<RequireRole roles={['VERIFIER', 'ADMIN']}><VerifierDashboardPage /></RequireRole>}
        />
        <Route
          path="admin"
          element={<RequireRole roles={['ADMIN']}><AdminPage /></RequireRole>}
        />

        {/* ===== Phase 3 / Phase 4 routes go here =====
            Example:
            <Route path="promises" element={<PromisesPage />} />
            <Route path="heatmap" element={<HeatmapPage />} />
        */}

        <Route path="*" element={<Navigate to="/" replace />} />
      </Route>
    </Routes>
  );
}
