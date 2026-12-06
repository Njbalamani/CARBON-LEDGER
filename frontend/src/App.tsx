import { Navigate, Route, Routes } from 'react-router-dom';
import type { ReactElement } from 'react';
import { useAuth } from './lib/auth';
import Layout from './components/Layout';
import LoginPage from './pages/LoginPage';
import DashboardPage from './pages/DashboardPage';
import OrganizationsPage from './pages/OrganizationsPage';
import FacilitiesPage from './pages/FacilitiesPage';
import ActivitiesPage from './pages/ActivitiesPage';
import FactorsPage from './pages/FactorsPage';
import CalculationsPage from './pages/CalculationsPage';
import SuppliersPage from './pages/SuppliersPage';
import ReductionsPage from './pages/ReductionsPage';
import ReportsPage from './pages/ReportsPage';
import AuditPage from './pages/AuditPage';
import UsersPage from './pages/UsersPage';
import ComparisonsPage from './pages/ComparisonsPage';

function Protected({ children }: { children: ReactElement }) {
  const { user, loading } = useAuth();
  if (loading) return <div className="min-h-screen flex items-center justify-center text-slate-500">Loading...</div>;
  if (!user) return <Navigate to="/login" replace />;
  return children;
}

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route path="/" element={<Protected><Layout /></Protected>}>
        <Route index element={<DashboardPage />} />
        <Route path="organizations" element={<OrganizationsPage />} />
        <Route path="facilities" element={<FacilitiesPage />} />
        <Route path="activities" element={<ActivitiesPage />} />
        <Route path="factors" element={<FactorsPage />} />
        <Route path="calculations" element={<CalculationsPage />} />
        <Route path="suppliers" element={<SuppliersPage />} />
        <Route path="reductions" element={<ReductionsPage />} />
        <Route path="comparisons" element={<ComparisonsPage />} />
        <Route path="reports" element={<ReportsPage />} />
        <Route path="audit" element={<AuditPage />} />
        <Route path="users" element={<UsersPage />} />
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}


