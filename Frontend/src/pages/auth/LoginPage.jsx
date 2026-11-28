import React, { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import AuthFeedback from '../../components/auth/AuthFeedback.jsx';
import AuthInput from '../../components/auth/AuthInput.jsx';
import AuthShell from '../../components/auth/AuthShell.jsx';
import AuthSubmitButton from '../../components/auth/AuthSubmitButton.jsx';
import PasswordInput from '../../components/auth/PasswordInput.jsx';
import useAuth from '../../hooks/useAuth.js';
import { getAuthErrorMessage, validateCredentials } from './authFormUtils.js';
import { getRoleHomePath } from '../../utils/auth.js';

function LoginPage() {
  const navigate = useNavigate();
  const location = useLocation();
  const { login } = useAuth();
  const [form, setForm] = useState({ email: '', password: '' });
  const [errors, setErrors] = useState({});
  const [formError, setFormError] = useState('');
  const [loading, setLoading] = useState(false);

  function updateField(event) {
    const { name, value } = event.target;
    setForm((current) => ({ ...current, [name]: value }));
    setErrors((current) => ({ ...current, [name]: '' }));
    setFormError('');
  }

  async function handleSubmit(event) {
    event.preventDefault();
    const validationErrors = validateCredentials(form);
    setErrors(validationErrors);
    setFormError('');

    if (Object.keys(validationErrors).length) {
      return;
    }

    setLoading(true);

    try {
      const session = await login({
        email: form.email.trim(),
        password: form.password,
      });

      navigate(getRoleHomePath(session.role), {
        replace: true,
        state: { notice: 'You are signed in.' },
      });
    } catch (error) {
      setFormError(
        getAuthErrorMessage(error, 'Sign in failed. Please review your details and try again.'),
      );
    } finally {
      setLoading(false);
    }
  }

  const successNotice =
    typeof location.state?.notice === 'string' ? location.state.notice : '';

  return (
    <AuthShell
      eyebrow="WELCOME BACK"
      heading="Sign in to TalentSync"
      description="Use your candidate or recruiter account to continue."
    >
      <AuthFeedback type="success">{successNotice}</AuthFeedback>
      <AuthFeedback>{formError}</AuthFeedback>

      <form className="auth-form" onSubmit={handleSubmit} noValidate>
        <AuthInput
          id="email"
          label="Email address"
          type="email"
          value={form.email}
          onChange={updateField}
          error={errors.email}
          placeholder="you@company.com"
          autoComplete="email"
        />
        <PasswordInput
          id="password"
          label="Password"
          value={form.password}
          onChange={updateField}
          error={errors.password}
          placeholder="Enter your password"
          autoComplete="current-password"
        />
        <AuthSubmitButton loading={loading}>Sign in</AuthSubmitButton>
      </form>

      <div className="auth-alternate-links">
        <p>
          Looking for a role? <Link to="/register/candidate">Create a candidate account</Link>
        </p>
        <p>
          Hiring for your team? <Link to="/register/recruiter">Register as a recruiter</Link>
        </p>
      </div>
    </AuthShell>
  );
}

export default LoginPage;
