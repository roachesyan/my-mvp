import React, { useEffect, useState } from 'react';
import { Table, Select, DatePicker, Typography, Space } from 'antd';
import type { ColumnsType } from 'antd/es/table';
import type { PageResult } from '@/types/api';
import type { LogItem } from '@/types/log';
import { logApi } from '@/services/logApi';

const { Title } = Typography;
const { RangePicker } = DatePicker;

const ACTION_OPTIONS = [
  { label: '全部', value: '' },
  { label: '登录', value: 'LOGIN' },
  { label: '上传', value: 'UPLOAD' },
  { label: '下载', value: 'DOWNLOAD' },
  { label: '删除', value: 'DELETE' },
  { label: '移动', value: 'MOVE' },
  { label: '创建', value: 'CREATE' },
  { label: '重命名', value: 'RENAME' },
  { label: '编辑', value: 'UPDATE' },
];

const Logs: React.FC = () => {
  const [data, setData] = useState<PageResult<LogItem> | null>(null);
  const [loading, setLoading] = useState(false);
  const [page, setPage] = useState(1);
  const [action, setAction] = useState<string>('');
  const [dateRange, setDateRange] = useState<[string, string] | null>(null);

  const load = async () => {
    setLoading(true);
    try {
      const params: Record<string, unknown> = { page, size: 20 };
      if (action) params.action = action;
      if (dateRange) {
        params.startDate = dateRange[0];
        params.endDate = dateRange[1];
      }
      const result = await logApi.list(params as Parameters<typeof logApi.list>[0]);
      setData(result);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, [page, action]);

  const columns: ColumnsType<LogItem> = [
    { title: '用户', dataIndex: 'username', width: 100 },
    { title: '操作', dataIndex: 'action', width: 100 },
    { title: '对象类型', dataIndex: 'targetType', width: 80 },
    { title: '对象ID', dataIndex: 'targetId', width: 80 },
    { title: '详情', dataIndex: 'detail', ellipsis: true },
    { title: 'IP', dataIndex: 'ip', width: 130 },
    { title: '时间', dataIndex: 'createdAt', width: 180 },
  ];

  return (
    <div>
      <Title level={4} style={{ marginBottom: 16 }}>操作日志</Title>
      <Space style={{ marginBottom: 16 }}>
        <Select
          value={action}
          onChange={(v) => { setAction(v); setPage(1); }}
          options={ACTION_OPTIONS}
          style={{ width: 120 }}
        />
        <RangePicker
          onChange={(_, ds) => {
            setDateRange(ds as [string, string] | null);
            setPage(1);
          }}
        />
      </Space>
      <Table<LogItem>
        rowKey="id"
        dataSource={data?.list ?? []}
        columns={columns}
        loading={loading}
        pagination={{
          current: page,
          total: data?.total ?? 0,
          pageSize: 20,
          onChange: setPage,
          showTotal: (t) => `共 ${t} 条`,
        }}
      />
    </div>
  );
};

export default Logs;
