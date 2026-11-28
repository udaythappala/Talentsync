import axios from 'axios';
import { isValidEmail } from '../../utils/auth.js';

export function validateCredentials({ email, password }) {
  const errors = {};

  if (!email.trim()) {
    errors.email = 'Enter your email address.';
  } else if (!isValidEmail(email.trim())) {
    errors.email = 'Enter a valid email address.';
  }

  if (!password) {
    errors.password = 'Enter your password.';
  }

  return errors;
}

export function validateRegistration({ fullName, email, password, recruiterRegistrationCode }) {
  const errors = validateCredentials({ email, password });

  if (!fullName.trim()) {
    errors.fullName = 'Enter your full name.';
  }

  if (password && password.length < 8) {
    errors.password = 'Use at least 8 characters for your password.';
  }

  if (recruiterRegistrationCode !== undefined && !recruiterRegistrationCode.trim()) {
    errors.recruiterRegistrationCode = 'Enter your recruiter registration code.';
  }

  return errors;
}

export function getAuthErrorMessage(error, fallback) {
  if (!axios.isAxiosError(error)) {
    return error instanceof Error ? error.message : fallback;
  }

  const status = error.response?.status;
  const responseData = error.response?.data;
  const backendMessage =
    typeof responseData?.message === 'string'
      ? responseData.message
      : typeof responseData?.error === 'string'
        ? responseData.error
        : '';
  const normalizedMessage = backendMessage.toLowerCase();

  if (
    status === 409 ||
    (normalizedMessage.includes('email') &&
      (normalizedMessage.includes('already') ||
        normalizedMessage.includes('exist') ||
        normalizedMessage.includes('duplicate')))
  ) {
    return 'An account with this email already exists. Try signing in instead.';
  }

  if (status === 401 || status === 403) {
    return 'The email or password is incorrect.';
  }

  if (backendMessage) {
    return backendMessage;
  }

  if (!error.response) {
    return 'Unable to reach the authentication service. Check that the API is running and try again.';
  }

  return fallback;
}
