export interface LoginRequest {
  username: string;
  password: string;
}

export interface RegisterRequest {
  username: string;
  password: string;
  nickname?: string;
}

export interface LoginResponse {
  token: string;
  user: UserInfo;
}

export interface UserInfo {
  id: number;
  username: string;
  nickname: string | null;
  role: 'ADMIN' | 'USER';
  avatar: string | null;
  status?: number;
  createdAt?: string;
}
