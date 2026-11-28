import api from './api.js';
import { normalizeRole } from '../utils/auth.js';

function parseAuthResponse(responseData) {
  const data = responseData?.data ?? responseData;
  const token = data?.accessToken ?? data?.token ?? data?.jwtToken ?? data?.jwt;
  const role = normalizeRole(data?.role ?? data?.user?.role);

  if (typeof token !== 'string' || !token.trim()) {
    throw new Error('The server response did not include an authentication token.');
  }

  if (!role) {
    throw new Error('The server response did not include a supported account role.');
  }

  return {
    token,
    role,
    user: data?.user ?? null,
  };
}

const authService = {
  async login(credentials) {
    const response = await api.post('/api/auth/login', credentials);
    return parseAuthResponse(response.data);
  },

  async register(registration) {
    const response = await api.post('/api/auth/register', registration);
    return response.data;
  },
};

export default authService;
