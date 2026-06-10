import React from 'react';
import { Card, Checkbox, Typography } from 'antd';
import { DeleteOutlined, SwapOutlined, EyeOutlined } from '@ant-design/icons';
import { useDispatch, useSelector } from 'react-redux';
import type { RootState } from '@/store';
import { toggleSelect } from '@/store/fileSlice';
import type { FileItem } from '@/types/file';

const { Text } = Typography;

interface FileGridProps {
  files: FileItem[];
  onPreview: (file: FileItem) => void;
  onMove: (file: FileItem) => void;
  onDelete: (id: number) => void;
}

const formatSize = (bytes: number): string => {
  if (bytes < 1024) return bytes + ' B';
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB';
  return (bytes / (1024 * 1024)).toFixed(1) + ' MB';
};

const FileGrid: React.FC<FileGridProps> = ({ files, onPreview, onMove, onDelete }) => {
  const dispatch = useDispatch();
  const selectedIds = useSelector((state: RootState) => state.file.selectedIds);

  return (
    <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(180px, 1fr))', gap: 16 }}>
      {files.map((file) => {
        const selected = selectedIds.includes(file.id);
        const thumbUrl = file.thumbnailPath ? `/uploads/thumbnails/${file.thumbnailPath}` : '';

        return (
          <Card
            key={file.id}
            hoverable
            size="small"
            style={{ borderColor: selected ? '#1677ff' : undefined, position: 'relative' }}
            cover={
              <div
                style={{ height: 160, display: 'flex', alignItems: 'center', justifyContent: 'center', background: '#fafafa', cursor: 'pointer', overflow: 'hidden' }}
                onClick={() => onPreview(file)}
              >
                {thumbUrl ? (
                  <img src={thumbUrl} alt={file.originalName} style={{ maxWidth: '100%', maxHeight: '100%', objectFit: 'contain' }} />
                ) : (
                  <EyeOutlined style={{ fontSize: 32, color: '#ccc' }} />
                )}
              </div>
            }
            actions={[
              <EyeOutlined key="preview" onClick={() => onPreview(file)} />,
              <SwapOutlined key="move" onClick={() => onMove(file)} />,
              <DeleteOutlined key="delete" onClick={() => onDelete(file.id)} />,
            ]}
          >
            <div style={{ position: 'absolute', top: 4, left: 4 }}>
              <Checkbox checked={selected} onChange={() => dispatch(toggleSelect(file.id))} />
            </div>
            <Text ellipsis style={{ width: '100%' }}>{file.originalName}</Text>
            <br />
            <Text type="secondary" style={{ fontSize: 12 }}>{formatSize(file.fileSize)}</Text>
          </Card>
        );
      })}
    </div>
  );
};

export default FileGrid;
