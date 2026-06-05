import { createSlice } from '@reduxjs/toolkit';

interface UiState {
  viewMode: 'grid' | 'list';
  sortBy: 'createdAt' | 'originalName' | 'fileSize';
  sortOrder: 'asc' | 'desc';
  sidebarCollapsed: boolean;
}

const initialState: UiState = {
  viewMode: 'grid',
  sortBy: 'createdAt',
  sortOrder: 'desc',
  sidebarCollapsed: false,
};

const uiSlice = createSlice({
  name: 'ui',
  initialState,
  reducers: {
    setViewMode(state, action) {
      state.viewMode = action.payload;
    },
    setSortBy(state, action) {
      state.sortBy = action.payload;
    },
    setSortOrder(state, action) {
      state.sortOrder = action.payload;
    },
    toggleSidebar(state) {
      state.sidebarCollapsed = !state.sidebarCollapsed;
    },
  },
});

export const { setViewMode, setSortBy, setSortOrder, toggleSidebar } = uiSlice.actions;
export default uiSlice.reducer;
