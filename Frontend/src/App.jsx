import React from 'react';
import { Navigate, Route, Routes } from 'react-router-dom';
import LandingPage from './pages/LandingPage.jsx';
import LoginPage from './pages/auth/LoginPage.jsx';
import RegisterPage from './pages/auth/RegisterPage.jsx';
import RoleDashboardPage from './pages/RoleDashboardPage.jsx';
import ProtectedRoute from './routes/ProtectedRoute.jsx';
import { AUTH_ROLES, ROLE_HOME_PATHS } from './utils/auth.js';

function App() {
  return (
    <Routes>
      <Route path="/" element={<LandingPage />} />
      <Route path="/login" element={<LoginPage />} />
      <Route
        path="/register/candidate"
        element={<RegisterPage role={AUTH_ROLES.CANDIDATE} />}
      />
      <Route
        path="/register/recruiter"
        element={<RegisterPage role={AUTH_ROLES.RECRUITER} />}
      />
      <Route element={<ProtectedRoute allowedRoles={[AUTH_ROLES.CANDIDATE]} />}>
        <Route
          path={ROLE_HOME_PATHS[AUTH_ROLES.CANDIDATE]}
          element={<RoleDashboardPage />}
        />
      </Route>
      <Route element={<ProtectedRoute allowedRoles={[AUTH_ROLES.RECRUITER]} />}>
        <Route
          path={ROLE_HOME_PATHS[AUTH_ROLES.RECRUITER]}
          element={<RoleDashboardPage />}
        />
      </Route>
      <Route element={<ProtectedRoute allowedRoles={[AUTH_ROLES.ADMIN]} />}>
        <Route
          path={ROLE_HOME_PATHS[AUTH_ROLES.ADMIN]}
          element={<RoleDashboardPage />}
        />
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}

export default App;
