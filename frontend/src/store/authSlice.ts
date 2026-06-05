import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import type { UserInfo } from '@/types/auth';
import { authApi } from '@/services/authApi';

interface AuthState {
  token: string | null;
  user: UserInfo | null;
  loading: boolean;
}

const initialState: AuthState = {
  token: localStorage.getItem('token'),
  user: null,
  loading: false,
};

export const fetchCurrentUser = createAsyncThunk(
  'auth/fetchCurrentUser',
  async () => {
    return await authApi.getMe();
  },
);

const authSlice = createSlice({
  name: 'auth',
  initialState,
  reducers: {
    setCredentials(state, action: { payload: { token: string; user: UserInfo } }) {
      state.token = action.payload.token;
      state.user = action.payload.user;
      localStorage.setItem('token', action.payload.token);
    },
    logout(state) {
      state.token = null;
      state.user = null;
      localStorage.removeItem('token');
    },
  },
  extraReducers: (builder) => {
    builder
      .addCase(fetchCurrentUser.pending, (state) => { state.loading = true; })
      .addCase(fetchCurrentUser.fulfilled, (state, action) => {
        state.user = action.payload;
        state.loading = false;
      })
      .addCase(fetchCurrentUser.rejected, (state) => {
        state.loading = false;
        state.token = null;
        localStorage.removeItem('token');
      });
  },
});

export const { setCredentials, logout } = authSlice.actions;
export default authSlice.reducer;
