import api from './api';
import type { ApiResponse, PageResult } from '@/types/api';
import type { LogItem, LogListParams } from '@/types/log';

export const logApi = {
  list: async (params: LogListParams): Promise<PageResult<LogItem>> => {
    const res = await api.get<ApiResponse<PageResult<LogItem>>>('/logs', { params });
    return res.data.data;
  },
};
