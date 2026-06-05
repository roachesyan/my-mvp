export interface LogItem {
  id: number;
  userId: number;
  username: string;
  action: string;
  targetType: string;
  targetId: number | null;
  detail: string | null;
  ip: string | null;
  createdAt: string;
}

export interface LogListParams {
  page?: number;
  size?: number;
  action?: string;
  startDate?: string;
  endDate?: string;
}

export interface StatsData {
  totalFiles: number;
  totalStorage: number;
  todayUploads: number;
  todayNewUsers: number | null;
  topUsers: TopUser[] | null;
}

export interface TopUser {
  userId: number;
  username: string;
  nickname: string | null;
  fileCount: number;
  storageUsed: number;
}
