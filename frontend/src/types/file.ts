export interface FileItem {
  id: number;
  folderId: number | null;
  originalName: string;
  thumbnailPath: string | null;
  filePath: string;
  fileSize: number;
  mimeType: string;
  width: number | null;
  height: number | null;
  userId: number;
  createdAt: string;
  deletedAt?: string | null;
  remainDays?: number | null;
}

export interface FileListParams {
  folderId?: number | null;
  page?: number;
  size?: number;
  sort?: 'createdAt' | 'originalName' | 'fileSize';
  order?: 'asc' | 'desc';
}

export interface MoveFileRequest {
  folderId: number | null;
}
