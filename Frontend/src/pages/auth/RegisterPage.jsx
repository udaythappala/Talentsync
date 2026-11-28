import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import AuthFeedback from '../../components/auth/AuthFeedback.jsx';
import AuthInput from '../../components/auth/AuthInput.jsx';
import AuthShell from '../../components/auth/AuthShell.jsx';
import AuthSubmitButton from '../../components/auth/AuthSubmitButton.jsx';
import PasswordInput from '../../components/auth/PasswordInput.jsx';
import authService from '../../services/authService.js';
import { AUTH_ROLES } from '../../utils/auth.js';
import { getAuthErrorMessage, validateRegistration } from './authFormUtils.js';

function RegisterPage({ role }) {
  const isRecruiter = role === AUTH_ROLES.RECRUITER;
  const navigate = useNavigate();
  const [form, setForm] = useState({
    fullName: '',
    email: '',
    password: '',
    ...(isRecruiter ? { recruiterRegistrationCode: '' } : {}),
  });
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
    const validationErrors = validateRegistration(form);
    setErrors(validationErrors);
    setFormError('');

    if (Object.keys(validationErrors).length) {
      return;
    }

    const registration = {
      fullName: form.fullName.trim(),
      email: form.email.trim(),
      password: form.password,
      role,
    };

    if (isRecruiter) {
      registration.recruiterRegistrationCode = form.recruiterRegistrationCode.trim();
    }

    setLoading(true);

    try {
      await authService.register(registration);
      navigate('/login', {
        replace: true,
        state: { notice: 'Your account was created. Sign in to continue.' },
      });
    } catch (error) {
      setFormError(
        getAuthErrorMessage(error, 'Registration failed. Please check your details and try again.'),
      );
    } finally {
      setLoading(false);
    }
  }

  const accountType = isRecruiter ? 'recruiter' : 'candidate';

  return (
    <AuthShell
      eyebrow="CREATE YOUR ACCOUNT"
      heading={`Join as a ${accountType}`}
      description={
        isRecruiter
          ? 'Create your recruiter account to get started with TalentSync.'
          : 'Create your candidate account and take the next step in your career.'
      }
    >
      <AuthFeedback>{formError}</AuthFeedback>

      <form className="auth-form" onSubmit={handleSubmit} noValidate>
        <AuthInput
          id="fullName"
          label="Full name"
          value={form.fullName}
          onChange={updateField}
          error={errors.fullName}
          placeholder="Your full name"
          autoComplete="name"
        />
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
          placeholder="Create a password"
          autoComplete="new-password"
          hint="Use at least 8 characters."
        />
        {isRecruiter && (
          <AuthInput
            id="recruiterRegistrationCode"
            label="Recruiter registration code"
            value={form.recruiterRegistrationCode}
            onChange={updateField}
            error={errors.recruiterRegistrationCode}
            placeholder="Enter the code provided to you"
            autoComplete="off"
          />
        )}
        <AuthSubmitButton loading={loading}>Create account</AuthSubmitButton>
      </form>

      <p className="auth-signin-link">
        Already have an account? <Link to="/login">Sign in</Link>
      </p>
    </AuthShell>
  );
}

export default RegisterPage;
