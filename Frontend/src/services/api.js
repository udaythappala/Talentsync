import axios from 'axios';
import {
  AUTH_SESSION_EXPIRED_EVENT,
  AUTH_SESSION_KEY,
  clearStoredSession,
} from './authStorage.js';

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080',
  headers: {
    Accept: 'application/json',
    'Content-Type': 'application/json',
  },
  timeout: 15000,
});

function isAuthenticationRequest(url = '') {
  return url.includes('/api/auth/login') || url.includes('/api/auth/register');
}

api.interceptors.request.use((config) => {
  if (isAuthenticationRequest(config.url)) {
    return config;
  }

  const serializedSession = window.sessionStorage.getItem(AUTH_SESSION_KEY);

  if (serializedSession) {
    const session = JSON.parse(serializedSession);

    if (typeof session?.token === 'string' && session.token) {
      config.headers.Authorization = `Bearer ${session.token}`;
    }
  }

  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    const hasBearerToken = Boolean(error.config?.headers?.Authorization);

    if (
      error.response?.status === 401 &&
      hasBearerToken &&
      !isAuthenticationRequest(error.config?.url)
    ) {
      clearStoredSession();
      window.dispatchEvent(new Event(AUTH_SESSION_EXPIRED_EVENT));
    }

    return Promise.reject(error);
  },
);

export default api;
