import React from 'react';
import { Table, Image } from 'antd';
import type { ColumnsType } from 'antd/es/table';
import type { FileItem } from '@/types/file';

interface FileListProps {
  files: FileItem[];
  loading: boolean;
  onPreview: (file: FileItem) => void;
}

const formatSize = (bytes: number): string => {
  if (bytes < 1024) return bytes + ' B';
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB';
  return (bytes / (1024 * 1024)).toFixed(1) + ' MB';
};

const FileList: React.FC<FileListProps> = ({ files, loading, onPreview }) => {
  const columns: ColumnsType<FileItem> = [
    {
      title: '缩略图',
      width: 80,
      render: (_, record) => {
        const thumbUrl = record.thumbnailPath ? `/uploads/thumbnails/${record.thumbnailPath}` : '';
        return thumbUrl ? (
          <Image src={thumbUrl} width={50} height={50} style={{ objectFit: 'contain' }} preview={false} />
        ) : null;
      },
    },
    { title: '文件名', dataIndex: 'originalName', ellipsis: true },
    { title: '大小', dataIndex: 'fileSize', width: 100, render: (v: number) => formatSize(v) },
    {
      title: '尺寸',
      width: 120,
      render: (_, record) => record.width && record.height ? `${record.width}×${record.height}` : '-',
    },
    { title: '上传时间', dataIndex: 'createdAt', width: 180 },
    {
      title: '操作',
      width: 80,
      render: (_, record) => (
        <a onClick={() => onPreview(record)}>预览</a>
      ),
    },
  ];

  return (
    <Table<FileItem>
      rowKey="id"
      dataSource={files}
      columns={columns}
      loading={loading}
      pagination={false}
      size="small"
    />
  );
};

export default FileList;
