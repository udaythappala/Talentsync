export const AUTH_ROLES = Object.freeze({
  CANDIDATE: 'CANDIDATE',
  RECRUITER: 'RECRUITER',
  ADMIN: 'ADMIN',
});

export const ROLE_HOME_PATHS = Object.freeze({
  [AUTH_ROLES.CANDIDATE]: '/candidate/dashboard',
  [AUTH_ROLES.RECRUITER]: '/recruiter/dashboard',
  [AUTH_ROLES.ADMIN]: '/admin/dashboard',
});

export function getRoleHomePath(role) {
  const path = ROLE_HOME_PATHS[role];

  if (!path) {
    throw new Error('Your account has an unsupported role. Please contact support.');
  }

  return path;
}

export function normalizeRole(role) {
  if (typeof role !== 'string') {
    return null;
  }

  const normalizedRole = role.trim().toUpperCase().replace(/^ROLE_/, '');

  return Object.values(AUTH_ROLES).includes(normalizedRole) ? normalizedRole : null;
}

export function isValidEmail(email) {
  return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email);
}
