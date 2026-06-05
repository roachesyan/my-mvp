import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import type { FileItem } from '@/types/file';
import { fileApi } from '@/services/fileApi';

interface FileState {
  items: FileItem[];
  total: number;
  page: number;
  size: number;
  currentFolderId: number | null;
  selectedIds: number[];
  loading: boolean;
}

const initialState: FileState = {
  items: [],
  total: 0,
  page: 1,
  size: 20,
  currentFolderId: null,
  selectedIds: [],
  loading: false,
};

export const fetchFiles = createAsyncThunk(
  'file/fetchFiles',
  async (params: { folderId?: number | null; page?: number; size?: number; sort?: 'createdAt' | 'originalName' | 'fileSize'; order?: 'asc' | 'desc' }) => {
    return await fileApi.list(params);
  },
);

const fileSlice = createSlice({
  name: 'file',
  initialState,
  reducers: {
    setCurrentFolder(state, action) {
      state.currentFolderId = action.payload;
      state.page = 1;
      state.selectedIds = [];
    },
    setSelectedIds(state, action) {
      state.selectedIds = action.payload;
    },
    toggleSelect(state, action) {
      const id = action.payload;
      if (state.selectedIds.includes(id)) {
        state.selectedIds = state.selectedIds.filter((i) => i !== id);
      } else {
        state.selectedIds.push(id);
      }
    },
    setPage(state, action) {
      state.page = action.payload;
    },
    setPageSize(state, action) {
      state.size = action.payload;
      state.page = 1;
    },
  },
  extraReducers: (builder) => {
    builder
      .addCase(fetchFiles.pending, (state) => { state.loading = true; })
      .addCase(fetchFiles.fulfilled, (state, action) => {
        state.items = action.payload.list;
        state.total = action.payload.total;
        state.page = action.payload.page;
        state.loading = false;
        state.selectedIds = [];
      })
      .addCase(fetchFiles.rejected, (state) => { state.loading = false; });
  },
});

export const { setCurrentFolder, setSelectedIds, toggleSelect, setPage, setPageSize } = fileSlice.actions;
export default fileSlice.reducer;
