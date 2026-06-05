export interface FolderItem {
  id: number;
  parentId: number | null;
  name: string;
  userId: number;
  createdAt: string;
  updatedAt: string;
}

export interface CreateFolderRequest {
  name: string;
  parentId?: number | null;
}

export interface RenameFolderRequest {
  name: string;
}
