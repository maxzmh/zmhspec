import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080',
  withCredentials: true,
});

// Auto-refresh token on 401
api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config;
    if (error.response?.status === 401 && !originalRequest._retry) {
      originalRequest._retry = true;
      try {
        await api.post('/auth/refresh');
        return api(originalRequest);
      } catch {
        window.location.href = '/login';
        return Promise.reject(error);
      }
    }
    return Promise.reject(error);
  }
);

export interface ApiResponse<T = void> {
  success: boolean;
  message: string;
  data: T;
}

export interface UserInfo {
  id: number;
  username: string;
  email: string;
  createdAt: string;
  oauthAccounts: { provider: string; providerUserId: string }[];
}

export const authApi = {
  register: (data: { username: string; email: string; password: string }) =>
    api.post<ApiResponse>('/auth/register', data),

  login: (data: { usernameOrEmail: string; password: string }) =>
    api.post<ApiResponse>('/auth/login', data),

  logout: () => api.post<ApiResponse>('/auth/logout'),

  refresh: () => api.post<ApiResponse>('/auth/refresh'),

  me: () => api.get<ApiResponse<UserInfo>>('/auth/me'),

  requestPasswordReset: (email: string) =>
    api.post<ApiResponse>('/auth/password-reset/request', { email }),

  confirmPasswordReset: (token: string, newPassword: string) =>
    api.post<ApiResponse>('/auth/password-reset/confirm', { token, newPassword }),
};

export default api;
