import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import type { FolderItem } from '@/types/folder';
import { folderApi } from '@/services/folderApi';

interface FolderState {
  items: FolderItem[];
  loading: boolean;
}

const initialState: FolderState = {
  items: [],
  loading: false,
};

export const fetchFolders = createAsyncThunk(
  'folder/fetchFolders',
  async () => {
    return await folderApi.list();
  },
);

const folderSlice = createSlice({
  name: 'folder',
  initialState,
  reducers: {},
  extraReducers: (builder) => {
    builder
      .addCase(fetchFolders.pending, (state) => { state.loading = true; })
      .addCase(fetchFolders.fulfilled, (state, action) => {
        state.items = action.payload;
        state.loading = false;
      })
      .addCase(fetchFolders.rejected, (state) => { state.loading = false; });
  },
});

export default folderSlice.reducer;
