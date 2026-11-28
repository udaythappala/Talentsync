import React from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { FiLogOut } from 'react-icons/fi';
import AuthFeedback from '../components/auth/AuthFeedback.jsx';
import useAuth from '../hooks/useAuth.js';
import { AUTH_ROLES } from '../utils/auth.js';

const ROLE_LABELS = {
  [AUTH_ROLES.CANDIDATE]: 'Candidate',
  [AUTH_ROLES.RECRUITER]: 'Recruiter',
  [AUTH_ROLES.ADMIN]: 'Administrator',
};

function RoleDashboardPage() {
  const { role, logout } = useAuth();
  const location = useLocation();
  const navigate = useNavigate();
  const label = ROLE_LABELS[role];
  const notice = typeof location.state?.notice === 'string' ? location.state.notice : '';

  function handleLogout() {
    logout();
    navigate('/login', {
      replace: true,
      state: { notice: 'You have been signed out.' },
    });
  }

  return (
    <main className="workspace-page">
      <nav className="workspace-nav">
        <a className="brand-lockup" href="/" aria-label="TalentSync home">
          <span className="brand-mark">TS</span>
          <span>TalentSync</span>
        </a>
        <button className="workspace-logout" type="button" onClick={handleLogout}>
          <FiLogOut aria-hidden="true" />
          Sign out
        </button>
      </nav>
      <section className="workspace-card">
        <AuthFeedback type="success">{notice}</AuthFeedback>
        <p className="auth-form-eyebrow">{label.toUpperCase()} ACCOUNT</p>
        <h1>Your TalentSync workspace is ready.</h1>
        <p>
          Your {label.toLowerCase()} experience will be available here in a future
          stage. Your account is signed in.
        </p>
        <button className="btn auth-submit-button workspace-signout" type="button" onClick={handleLogout}>
          <FiLogOut aria-hidden="true" />
          Sign out
        </button>
      </section>
    </main>
  );
}

export default RoleDashboardPage;
