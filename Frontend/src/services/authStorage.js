import { normalizeRole } from '../utils/auth.js';

export const AUTH_SESSION_KEY = 'talentsync.auth.session';
export const AUTH_SESSION_EXPIRED_EVENT = 'talentsync:auth-session-expired';

export function getTokenExpiry(token) {
  if (typeof token !== 'string') {
    return null;
  }

  const encodedPayload = token.split('.')[1];

  if (!encodedPayload) {
    return null;
  }

  try {
    const base64 = encodedPayload.replace(/-/g, '+').replace(/_/g, '/');
    const payload = JSON.parse(window.atob(base64));

    return typeof payload.exp === 'number' ? payload.exp * 1000 : null;
  } catch {
    return null;
  }
}

export function clearStoredSession() {
  if (typeof window !== 'undefined') {
    window.sessionStorage.removeItem(AUTH_SESSION_KEY);
  }
}

export function notifySessionExpired() {
  if (typeof window !== 'undefined') {
    clearStoredSession();
    window.dispatchEvent(new Event(AUTH_SESSION_EXPIRED_EVENT));
  }
}

export function readStoredSession() {
  if (typeof window === 'undefined') {
    return null;
  }

  const serializedSession = window.sessionStorage.getItem(AUTH_SESSION_KEY);

  if (!serializedSession) {
    return null;
  }

  try {
    const session = JSON.parse(serializedSession);
    const role = normalizeRole(session?.role);

    if (typeof session?.token !== 'string' || !session.token || !role) {
      clearStoredSession();
      return null;
    }

    const expiresAt = getTokenExpiry(session.token);

    if (expiresAt !== null && expiresAt <= Date.now()) {
      clearStoredSession();
      return null;
    }

    return { token: session.token, role, user: session.user ?? null };
  } catch {
    clearStoredSession();
    return null;
  }
}

export function storeSession(session) {
  window.sessionStorage.setItem(AUTH_SESSION_KEY, JSON.stringify(session));
}
