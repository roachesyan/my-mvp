import api from './api';
import type { ApiResponse } from '@/types/api';
import type { StatsData } from '@/types/log';

export const dashboardApi = {
  getStats: async (): Promise<StatsData> => {
    const res = await api.get<ApiResponse<StatsData>>('/dashboard/stats');
    return res.data.data;
  },
};
