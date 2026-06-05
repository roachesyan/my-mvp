import api from './api';
import type { ApiResponse } from '@/types/api';
import type { FolderItem, CreateFolderRequest, RenameFolderRequest } from '@/types/folder';

export const folderApi = {
  list: async (parentId?: number | null): Promise<FolderItem[]> => {
    const params: Record<string, string> = {};
    if (parentId != null) params.parentId = parentId.toString();
    const res = await api.get<ApiResponse<FolderItem[]>>('/folders', { params });
    return res.data.data;
  },

  create: async (data: CreateFolderRequest): Promise<FolderItem> => {
    const res = await api.post<ApiResponse<FolderItem>>('/folders', data);
    return res.data.data;
  },

  rename: async (id: number, data: RenameFolderRequest): Promise<FolderItem> => {
    const res = await api.put<ApiResponse<FolderItem>>(`/folders/${id}`, data);
    return res.data.data;
  },

  delete: async (id: number): Promise<void> => {
    await api.delete(`/folders/${id}`);
  },
};
