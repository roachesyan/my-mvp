import api from './api';
import type { ApiResponse } from '@/types/api';
import type { LoginResponse, UserInfo } from '@/types/auth';
import type { LoginRequest, RegisterRequest } from '@/types/auth';

export const authApi = {
  login: async (data: LoginRequest): Promise<LoginResponse> => {
    const res = await api.post<ApiResponse<LoginResponse>>('/auth/login', data);
    return res.data.data;
  },

  register: async (data: RegisterRequest): Promise<UserInfo> => {
    const res = await api.post<ApiResponse<UserInfo>>('/auth/register', data);
    return res.data.data;
  },

  getMe: async (): Promise<UserInfo> => {
    const res = await api.get<ApiResponse<UserInfo>>('/auth/me');
    return res.data.data;
  },
};
