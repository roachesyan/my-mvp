import React from 'react';
import { Modal, Descriptions, Image, Space, Button } from 'antd';
import { LeftOutlined, RightOutlined, DownloadOutlined } from '@ant-design/icons';
import type { FileItem } from '@/types/file';
import { fileApi } from '@/services/fileApi';

interface FilePreviewProps {
  file: FileItem;
  files: FileItem[];
  onClose: () => void;
  onChange: (file: FileItem) => void;
}

const formatSize = (bytes: number): string => {
  if (bytes < 1024) return bytes + ' B';
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB';
  return (bytes / (1024 * 1024)).toFixed(1) + ' MB';
};

const FilePreview: React.FC<FilePreviewProps> = ({ file, files, onClose, onChange }) => {
  const currentIndex = files.findIndex((f) => f.id === file.id);
  const hasPrev = currentIndex > 0;
  const hasNext = currentIndex < files.length - 1;
  const imageUrl = `/uploads/${file.filePath}`;

  return (
    <Modal
      title={file.originalName}
      open
      onCancel={onClose}
      width={800}
      footer={null}
    >
      <div style={{ display: 'flex', gap: 24 }}>
        <div style={{ flex: 1, display: 'flex', justifyContent: 'center', alignItems: 'center', background: '#fafafa', borderRadius: 8, padding: 16 }}>
          <Image src={imageUrl} style={{ maxHeight: 500, objectFit: 'contain' }} preview={false} />
        </div>
        <div style={{ width: 250 }}>
          <Descriptions column={1} size="small">
            <Descriptions.Item label="文件名">{file.originalName}</Descriptions.Item>
            <Descriptions.Item label="大小">{formatSize(file.fileSize)}</Descriptions.Item>
            <Descriptions.Item label="尺寸">{file.width && file.height ? `${file.width}×${file.height}` : '-'}</Descriptions.Item>
            <Descriptions.Item label="类型">{file.mimeType}</Descriptions.Item>
            <Descriptions.Item label="上传时间">{file.createdAt}</Descriptions.Item>
          </Descriptions>
          <Space style={{ marginTop: 16 }}>
            <Button icon={<LeftOutlined />} disabled={!hasPrev} onClick={() => hasPrev && onChange(files[currentIndex - 1])} />
            <Button icon={<RightOutlined />} disabled={!hasNext} onClick={() => hasNext && onChange(files[currentIndex + 1])} />
            <a href={fileApi.downloadUrl(file.id)} download>
              <Button icon={<DownloadOutlined />}>下载</Button>
            </a>
          </Space>
        </div>
      </div>
    </Modal>
  );
};

export default FilePreview;
