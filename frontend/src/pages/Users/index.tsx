import React, { useEffect, useState } from 'react';
import { Table, Button, Space, Input, Popconfirm, message, Typography, Tag } from 'antd';
import { EditOutlined, DeleteOutlined, SearchOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import type { PageResult } from '@/types/api';
import type { UserItem } from '@/types/user';
import { userApi } from '@/services/userApi';
import UserForm from './UserForm';

const { Title } = Typography;

const Users: React.FC = () => {
  const [data, setData] = useState<PageResult<UserItem> | null>(null);
  const [loading, setLoading] = useState(false);
  const [page, setPage] = useState(1);
  const [keyword, setKeyword] = useState('');
  const [editUser, setEditUser] = useState<UserItem | null>(null);

  const load = async () => {
    setLoading(true);
    try {
      const result = await userApi.list(page, 20, keyword || undefined);
      setData(result);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, [page]);

  const handleUpdate = async (values: { nickname?: string; role?: string; status?: number }) => {
    if (!editUser) return;
    await userApi.update(editUser.id, {
      nickname: values.nickname,
      role: values.role as 'ADMIN' | 'USER' | undefined,
      status: values.status,
    });
    message.success('更新成功');
    setEditUser(null);
    load();
  };

  const handleDelete = async (id: number) => {
    await userApi.delete(id);
    message.success('删除成功');
    load();
  };

  const columns: ColumnsType<UserItem> = [
    { title: '用户名', dataIndex: 'username' },
    { title: '昵称', dataIndex: 'nickname' },
    {
      title: '角色',
      dataIndex: 'role',
      width: 100,
      render: (v: string) => <Tag color={v === 'ADMIN' ? 'blue' : 'default'}>{v === 'ADMIN' ? '管理员' : '用户'}</Tag>,
    },
    {
      title: '状态',
      dataIndex: 'status',
      width: 80,
      render: (v: number) => <Tag color={v === 1 ? 'green' : 'red'}>{v === 1 ? '启用' : '禁用'}</Tag>,
    },
    { title: '注册时间', dataIndex: 'createdAt', width: 180 },
    {
      title: '操作',
      width: 120,
      render: (_, record) => (
        <Space>
          <Button size="small" icon={<EditOutlined />} onClick={() => setEditUser(record)} />
          <Popconfirm title="确定删除？" onConfirm={() => handleDelete(record.id)}>
            <Button size="small" danger icon={<DeleteOutlined />} />
          </Popconfirm>
        </Space>
      ),
    },
  ];

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 16 }}>
        <Title level={4} style={{ margin: 0 }}>用户管理</Title>
        <Space>
          <Input
            placeholder="搜索用户名或昵称"
            prefix={<SearchOutlined />}
            value={keyword}
            onChange={(e) => setKeyword(e.target.value)}
            onPressEnter={() => { setPage(1); load(); }}
            style={{ width: 250 }}
            allowClear
          />
        </Space>
      </div>
      <Table<UserItem>
        rowKey="id"
        dataSource={data?.list ?? []}
        columns={columns}
        loading={loading}
        pagination={{
          current: page,
          total: data?.total ?? 0,
          pageSize: 20,
          onChange: setPage,
          showTotal: (t) => `共 ${t} 个用户`,
        }}
      />
      <UserForm
        visible={editUser !== null}
        user={editUser}
        onOk={handleUpdate}
        onCancel={() => setEditUser(null)}
      />
    </div>
  );
};

export default Users;
