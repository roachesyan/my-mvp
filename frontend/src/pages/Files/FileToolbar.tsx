import React from 'react';
import { Space, Button, Select, Popconfirm, message } from 'antd';
import {
  AppstoreOutlined,
  UnorderedListOutlined,
  DeleteOutlined,
  SwapOutlined,
  FolderAddOutlined,
} from '@ant-design/icons';
import { useDispatch, useSelector } from 'react-redux';
import type { RootState } from '@/store';
import { setViewMode, setSortBy, setSortOrder } from '@/store/uiSlice';
import { fileApi } from '@/services/fileApi';
import { fetchFiles, setSelectedIds } from '@/store/fileSlice';

interface FileToolbarProps {
  onUploadClick: () => void;
  onCreateFolder: () => void;
  onMoveClick: () => void;
}

const FileToolbar: React.FC<FileToolbarProps> = ({ onUploadClick, onCreateFolder, onMoveClick }) => {
  const dispatch = useDispatch();
  const { viewMode, sortBy, sortOrder } = useSelector((state: RootState) => state.ui);
  const { selectedIds, currentFolderId } = useSelector((state: RootState) => state.file);

  const handleBatchDelete = async () => {
    for (const id of selectedIds) {
      await fileApi.delete(id);
    }
    message.success(`已删除 ${selectedIds.length} 个文件`);
    dispatch(setSelectedIds([]));
    dispatch(fetchFiles({ folderId: currentFolderId }) as never);
  };

  return (
    <Space style={{ marginBottom: 16 }} wrap>
      <Button
        icon={viewMode === 'grid' ? <UnorderedListOutlined /> : <AppstoreOutlined />}
        onClick={() => dispatch(setViewMode(viewMode === 'grid' ? 'list' : 'grid'))}
      />
      <Select value={sortBy} onChange={(v) => dispatch(setSortBy(v))} style={{ width: 120 }}>
        <Select.Option value="createdAt">上传时间</Select.Option>
        <Select.Option value="originalName">文件名</Select.Option>
        <Select.Option value="fileSize">文件大小</Select.Option>
      </Select>
      <Select value={sortOrder} onChange={(v) => dispatch(setSortOrder(v))} style={{ width: 100 }}>
        <Select.Option value="desc">倒序</Select.Option>
        <Select.Option value="asc">正序</Select.Option>
      </Select>
      <Button type="primary" icon={<FolderAddOutlined />} onClick={onCreateFolder}>新建文件夹</Button>
      <Button type="primary" onClick={onUploadClick}>上传</Button>
      {selectedIds.length > 0 && (
        <>
          <Button icon={<SwapOutlined />} onClick={onMoveClick}>移动 ({selectedIds.length})</Button>
          <Popconfirm title={`确定删除 ${selectedIds.length} 个文件？`} onConfirm={handleBatchDelete}>
            <Button danger icon={<DeleteOutlined />}>删除 ({selectedIds.length})</Button>
          </Popconfirm>
        </>
      )}
    </Space>
  );
};

export default FileToolbar;
