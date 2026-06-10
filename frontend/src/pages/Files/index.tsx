import React, { useEffect, useState, useCallback } from 'react';
import { Pagination, Modal, Input, message } from 'antd';
import { useDispatch, useSelector } from 'react-redux';
import type { RootState } from '@/store';
import { fetchFiles, setPage, setPageSize } from '@/store/fileSlice';
import { fetchFolders } from '@/store/folderSlice';
import { fileApi } from '@/services/fileApi';
import { folderApi } from '@/services/folderApi';
import FileToolbar from './FileToolbar';
import FileGrid from './FileGrid';
import FileList from './FileList';
import UploadModal from './UploadModal';
import FilePreview from './FilePreview';
import MoveModal from './MoveModal';
import type { FileItem } from '@/types/file';

const Files: React.FC = () => {
  const dispatch = useDispatch();
  const { items, total, page, size, currentFolderId, loading, selectedIds } = useSelector(
    (state: RootState) => state.file,
  );
  const { viewMode, sortBy, sortOrder } = useSelector((state: RootState) => state.ui);
  const [uploadVisible, setUploadVisible] = useState(false);
  const [previewFile, setPreviewFile] = useState<FileItem | null>(null);
  const [moveFileId, setMoveFileId] = useState<number | null>(null);
  const [folderModalVisible, setFolderModalVisible] = useState(false);
  const [newFolderName, setNewFolderName] = useState('');

  const loadFiles = useCallback(() => {
    dispatch(fetchFiles({
      folderId: currentFolderId,
      page,
      size,
      sort: sortBy,
      order: sortOrder,
    }) as never);
  }, [dispatch, currentFolderId, page, size, sortBy, sortOrder]);

  useEffect(() => {
    loadFiles();
  }, [loadFiles]);

  const handleDelete = async (id: number) => {
    await fileApi.delete(id);
    message.success('已移入回收站');
    loadFiles();
  };

  const handleCreateFolder = async () => {
    if (!newFolderName.trim()) return;
    await folderApi.create({ name: newFolderName, parentId: currentFolderId });
    message.success('文件夹创建成功');
    setFolderModalVisible(false);
    setNewFolderName('');
    dispatch(fetchFolders() as never);
  };

  const handleMove = async (targetFolderId: number | null) => {
    if (moveFileId !== null) {
      await fileApi.move(moveFileId, { folderId: targetFolderId });
      message.success('移动成功');
      setMoveFileId(null);
      loadFiles();
    }
  };

  return (
    <div>
      <FileToolbar
        onUploadClick={() => setUploadVisible(true)}
        onCreateFolder={() => setFolderModalVisible(true)}
        onMoveClick={() => {
          if (selectedIds.length > 0) setMoveFileId(selectedIds[0]);
        }}
      />

      {viewMode === 'grid' ? (
        <FileGrid
          files={items}
          onPreview={setPreviewFile}
          onMove={(f) => setMoveFileId(f.id)}
          onDelete={handleDelete}
        />
      ) : (
        <FileList
          files={items}
          loading={loading}
          onPreview={setPreviewFile}
        />
      )}

      <div style={{ marginTop: 16, textAlign: 'right' }}>
        <Pagination
          current={page}
          pageSize={size}
          total={total}
          showSizeChanger
          pageSizeOptions={['20', '40', '60']}
          showTotal={(t) => `共 ${t} 个文件`}
          onChange={(p, s) => {
            dispatch(setPage(p));
            dispatch(setPageSize(s));
          }}
        />
      </div>

      <UploadModal
        visible={uploadVisible}
        folderId={currentFolderId}
        onClose={() => { setUploadVisible(false); loadFiles(); }}
      />

      {previewFile && (
        <FilePreview
          file={previewFile}
          files={items}
          onClose={() => setPreviewFile(null)}
          onChange={(f) => setPreviewFile(f)}
        />
      )}

      {moveFileId !== null && (
        <MoveModal
          fileId={moveFileId}
          onMove={handleMove}
          onCancel={() => setMoveFileId(null)}
        />
      )}

      <Modal
        title="新建文件夹"
        open={folderModalVisible}
        onOk={handleCreateFolder}
        onCancel={() => setFolderModalVisible(false)}
      >
        <Input
          placeholder="文件夹名称"
          value={newFolderName}
          onChange={(e) => setNewFolderName(e.target.value)}
          onPressEnter={handleCreateFolder}
        />
      </Modal>
    </div>
  );
};

export default Files;
