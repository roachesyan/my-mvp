import api from './api';
import type { ApiResponse, PageResult } from '@/types/api';
import type { FileItem, FileListParams, MoveFileRequest } from '@/types/file';

export const fileApi = {
  list: async (params: FileListParams): Promise<PageResult<FileItem>> => {
    const res = await api.get<ApiResponse<PageResult<FileItem>>>('/files', { params });
    return res.data.data;
  },

  upload: async (files: File[], folderId?: number | null): Promise<FileItem[]> => {
    const formData = new FormData();
    files.forEach((f) => formData.append('files', f));
    if (folderId != null) {
      formData.append('folderId', folderId.toString());
    }
    const res = await api.post<ApiResponse<FileItem[]>>('/files/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
    return res.data.data;
  },

  move: async (id: number, data: MoveFileRequest): Promise<void> => {
    await api.put(`/files/${id}/move`, data);
  },

  delete: async (id: number): Promise<void> => {
    await api.delete(`/files/${id}`);
  },

  downloadUrl: (id: number): string => `/api/files/${id}/download`,
};
