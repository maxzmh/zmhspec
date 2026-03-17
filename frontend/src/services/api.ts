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
    // Don't retry refresh requests themselves to prevent infinite loops
    if (originalRequest.url === '/auth/refresh') {
      if (window.location.pathname !== '/login') {
        window.location.href = '/login';
      }
      return Promise.reject(error);
    }
    if (error.response?.status === 401 && !originalRequest._retry) {
      originalRequest._retry = true;
      try {
        await api.post('/auth/refresh');
        return api(originalRequest);
      } catch {
        if (window.location.pathname !== '/login') {
          window.location.href = '/login';
        }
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
  nickname: string | null;
  avatarUrl: string | null;
  hasPassword: boolean;
  role: string;
  createdAt: string;
  oauthAccounts: { provider: string; providerUserId: string }[];
}

export interface AdminUser {
  id: number;
  username: string;
  email: string;
  nickname: string | null;
  status: string;
  role: string;
  createdAt: string;
  deletedAt: string | null;
}

export interface PageResult<T> {
  items: T[];
  total: number;
  page: number;
  size: number;
}

export const authApi = {
  register: (data: { username: string; email: string; password: string }) =>
    api.post<ApiResponse>('/auth/register', data),

  login: (data: { usernameOrEmail: string; password: string }) =>
    api.post<ApiResponse>('/auth/login', data),

  logout: () => api.post<ApiResponse>('/auth/logout'),

  refresh: () => api.post<ApiResponse>('/auth/refresh'),

  me: () => api.get<ApiResponse<UserInfo>>('/auth/me'),

  updateProfile: (data: { nickname?: string; avatarUrl?: string }) =>
    api.put<ApiResponse>('/auth/profile', data),

  changePassword: (data: { oldPassword: string; newPassword: string }) =>
    api.put<ApiResponse>('/auth/password', data),

  setPassword: (password: string) =>
    api.post<ApiResponse>('/auth/password/set', { password }),

  unlinkOAuth: (provider: string) =>
    api.delete<ApiResponse>(`/auth/oauth/${provider}`),

  deactivateAccount: () =>
    api.delete<ApiResponse>('/auth/account'),

  recoverAccount: (data: { email: string; password: string; newUsername?: string }) =>
    api.post<ApiResponse>('/auth/account/recover', data),

  requestPasswordReset: (email: string) =>
    api.post<ApiResponse>('/auth/password-reset/request', { email }),

  confirmPasswordReset: (token: string, newPassword: string) =>
    api.post<ApiResponse>('/auth/password-reset/confirm', { token, newPassword }),
};

export const adminApi = {
  listUsers: (params: { keyword?: string; page?: number; size?: number }) =>
    api.get<ApiResponse<PageResult<AdminUser>>>('/admin/users', { params }),

  updateRole: (id: number, role: string) =>
    api.put<ApiResponse>(`/admin/users/${id}/role`, { role }),

  updateStatus: (id: number, status: string) =>
    api.put<ApiResponse>(`/admin/users/${id}/status`, { status }),
};

export default api;
