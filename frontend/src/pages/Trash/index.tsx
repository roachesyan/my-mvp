import React, { useEffect, useState } from 'react';
import { Table, Button, Popconfirm, message, Typography, Tag, Space } from 'antd';
import { UndoOutlined, DeleteOutlined, ClearOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import type { PageResult, ApiResponse } from '@/types/api';
import type { FileItem } from '@/types/file';
import api from '@/services/api';

const { Title } = Typography;

const formatSize = (bytes: number): string => {
  if (bytes < 1024) return bytes + ' B';
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB';
  return (bytes / (1024 * 1024)).toFixed(1) + ' MB';
};

const Trash: React.FC = () => {
  const [data, setData] = useState<PageResult<FileItem> | null>(null);
  const [loading, setLoading] = useState(false);
  const [page, setPage] = useState(1);

  const load = async () => {
    setLoading(true);
    try {
      const res = await api.get<ApiResponse<PageResult<FileItem>>>('/trash', { params: { page, size: 20 } });
      setData(res.data.data);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, [page]);

  const handleRestore = async (id: number) => {
    await api.post(`/trash/${id}/restore`);
    message.success('已恢复');
    load();
  };

  const handlePermanentDelete = async (id: number) => {
    await api.delete(`/trash/${id}`);
    message.success('已永久删除');
    load();
  };

  const handleEmpty = async () => {
    await api.delete('/trash');
    message.success('回收站已清空');
    load();
  };

  const columns: ColumnsType<FileItem> = [
    {
      title: '缩略图',
      width: 80,
      render: (_, record) => {
        const thumbUrl = record.thumbnailPath ? `/uploads/thumbnails/${record.thumbnailPath}` : '';
        return thumbUrl ? <img src={thumbUrl} width={50} height={50} style={{ objectFit: 'contain' }} /> : '-';
      },
    },
    { title: '文件名', dataIndex: 'originalName', ellipsis: true },
    { title: '大小', dataIndex: 'fileSize', width: 100, render: (v: number) => formatSize(v) },
    { title: '删除时间', dataIndex: 'deletedAt', width: 180 },
    {
      title: '剩余天数',
      width: 100,
      render: (_, record) => (
        <Tag color={(record.remainDays ?? 0) < 7 ? 'red' : 'blue'}>{record.remainDays} 天</Tag>
      ),
    },
    {
      title: '操作',
      width: 150,
      render: (_, record) => (
        <Space>
          <Button size="small" icon={<UndoOutlined />} onClick={() => handleRestore(record.id)}>恢复</Button>
          <Popconfirm title="永久删除不可恢复，确定？" onConfirm={() => handlePermanentDelete(record.id)}>
            <Button size="small" danger icon={<DeleteOutlined />}>删除</Button>
          </Popconfirm>
        </Space>
      ),
    },
  ];

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 16 }}>
        <Title level={4} style={{ margin: 0 }}>回收站</Title>
        <Popconfirm title="清空回收站不可恢复，确定？" onConfirm={handleEmpty}>
          <Button danger icon={<ClearOutlined />} disabled={!data || data.list.length === 0}>清空回收站</Button>
        </Popconfirm>
      </div>
      <Table<FileItem>
        rowKey="id"
        dataSource={data?.list ?? []}
        columns={columns}
        loading={loading}
        pagination={{
          current: page,
          total: data?.total ?? 0,
          pageSize: 20,
          onChange: setPage,
          showTotal: (t) => `共 ${t} 个文件`,
        }}
      />
    </div>
  );
};

export default Trash;
