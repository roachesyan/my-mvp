export interface UserItem {
  id: number;
  username: string;
  nickname: string | null;
  role: 'ADMIN' | 'USER';
  status: number;
  avatar: string | null;
  fileCount?: number;
  storageUsed?: number;
  createdAt: string;
}

export interface UserUpdateRequest {
  nickname?: string;
  role?: 'ADMIN' | 'USER';
  status?: number;
}
