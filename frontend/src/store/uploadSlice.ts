import { createSlice } from '@reduxjs/toolkit';

interface UploadProgress {
  fileName: string;
  progress: number;
  status: 'pending' | 'uploading' | 'done' | 'error';
}

interface UploadState {
  visible: boolean;
  folderId: number | null;
  files: UploadProgress[];
  totalCount: number;
  doneCount: number;
}

const initialState: UploadState = {
  visible: false,
  folderId: null,
  files: [],
  totalCount: 0,
  doneCount: 0,
};

const uploadSlice = createSlice({
  name: 'upload',
  initialState,
  reducers: {
    openUploadModal(state, action: { payload: { folderId: number | null; fileNames: string[] } }) {
      state.visible = true;
      state.folderId = action.payload.folderId;
      state.totalCount = action.payload.fileNames.length;
      state.doneCount = 0;
      state.files = action.payload.fileNames.map((name) => ({
        fileName: name,
        progress: 0,
        status: 'pending' as const,
      }));
    },
    closeUploadModal(state) {
      state.visible = false;
      state.files = [];
    },
    updateProgress(state, action: { payload: { index: number; progress: number } }) {
      const file = state.files[action.payload.index];
      if (file) {
        file.progress = action.payload.progress;
        file.status = 'uploading';
      }
    },
    markDone(state, action: { payload: number }) {
      const file = state.files[action.payload];
      if (file) {
        file.progress = 100;
        file.status = 'done';
        state.doneCount++;
      }
    },
    markError(state, action: { payload: number }) {
      const file = state.files[action.payload];
      if (file) {
        file.status = 'error';
        state.doneCount++;
      }
    },
  },
});

export const { openUploadModal, closeUploadModal, updateProgress, markDone, markError } = uploadSlice.actions;
export default uploadSlice.reducer;
