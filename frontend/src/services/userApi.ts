import api from './api';
import type { ApiResponse, PageResult } from '@/types/api';
import type { UserItem, UserUpdateRequest } from '@/types/user';

export const userApi = {
  list: async (page: number, size: number, keyword?: string): Promise<PageResult<UserItem>> => {
    const params: Record<string, string | number> = { page, size };
    if (keyword) params.keyword = keyword;
    const res = await api.get<ApiResponse<PageResult<UserItem>>>('/users', { params });
    return res.data.data;
  },

  update: async (id: number, data: UserUpdateRequest): Promise<UserItem> => {
    const res = await api.put<ApiResponse<UserItem>>(`/users/${id}`, data);
    return res.data.data;
  },

  delete: async (id: number): Promise<void> => {
    await api.delete(`/users/${id}`);
  },
};
