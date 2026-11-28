import React, { createContext, useCallback, useEffect, useMemo, useState } from 'react';
import authService from '../services/authService.js';
import {
  AUTH_SESSION_EXPIRED_EVENT,
  clearStoredSession,
  getTokenExpiry,
  notifySessionExpired,
  readStoredSession,
  storeSession,
} from '../services/authStorage.js';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [session, setSession] = useState(readStoredSession);

  const logout = useCallback(() => {
    clearStoredSession();
    setSession(null);
  }, []);

  const login = useCallback(async (credentials) => {
    const authenticatedSession = await authService.login(credentials);
    storeSession(authenticatedSession);
    setSession(authenticatedSession);
    return authenticatedSession;
  }, []);

  useEffect(() => {
    const handleSessionExpired = () => setSession(null);

    window.addEventListener(AUTH_SESSION_EXPIRED_EVENT, handleSessionExpired);

    return () => {
      window.removeEventListener(AUTH_SESSION_EXPIRED_EVENT, handleSessionExpired);
    };
  }, []);

  useEffect(() => {
    if (!session) {
      return undefined;
    }

    const expiresAt = getTokenExpiry(session.token);

    if (expiresAt === null) {
      return undefined;
    }

    const timeoutId = window.setTimeout(
      notifySessionExpired,
      Math.max(expiresAt - Date.now(), 0),
    );

    return () => window.clearTimeout(timeoutId);
  }, [session]);

  const value = useMemo(
    () => ({
      session,
      role: session?.role ?? null,
      isAuthenticated: Boolean(session),
      login,
      logout,
    }),
    [session, login, logout],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export default AuthContext;
