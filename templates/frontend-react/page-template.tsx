/**
 * React 页面模板
 *
 * 使用说明：
 * 1. 复制此模板到 src/pages/ 目录下的对应模块文件夹
 * 2. 将 PageName 替换为实际页面名
 * 3. 在 types/ 中定义类型
 * 4. 在 services/ 中定义 API 调用
 * 5. 在 router/ 中注册路由
 */

import React, { useEffect, useState, useCallback } from 'react';
import { Table, Button, Space, Input, message, Modal, Form } from 'antd';
import { PlusOutlined, SearchOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import type { PageNameItem, CreatePageNameDTO, UpdatePageNameDTO } from '@/types/pageName';
import { PageNameService } from '@/services/pageNameService';

const PAGE_SIZE = 10;

const PageNamePage: React.FC = () => {
  const [data, setData] = useState<PageNameItem[]>([]);
  const [loading, setLoading] = useState(false);
  const [total, setTotal] = useState(0);
  const [page, setPage] = useState(1);
  const [keyword, setKeyword] = useState('');
  const [modalVisible, setModalVisible] = useState(false);
  const [editingItem, setEditingItem] = useState<PageNameItem | null>(null);
  const [form] = Form.useForm();

  const fetchData = useCallback(async () => {
    setLoading(true);
    try {
      const result = await PageNameService.list(page, PAGE_SIZE, keyword);
      setData(result.items);
      setTotal(result.total);
    } catch (error) {
      message.error('获取数据失败');
    } finally {
      setLoading(false);
    }
  }, [page, keyword]);

  useEffect(() => {
    fetchData();
  }, [fetchData]);

  const handleCreate = () => {
    setEditingItem(null);
    form.resetFields();
    setModalVisible(true);
  };

  const handleEdit = (record: PageNameItem) => {
    setEditingItem(record);
    form.setFieldsValue(record);
    setModalVisible(true);
  };

  const handleSubmit = async () => {
    try {
      const values = await form.validateFields();
      if (editingItem) {
        await PageNameService.update(editingItem.id, values as UpdatePageNameDTO);
        message.success('更新成功');
      } else {
        await PageNameService.create(values as CreatePageNameDTO);
        message.success('创建成功');
      }
      setModalVisible(false);
      fetchData();
    } catch {
      // 表单校验失败
    }
  };

  const handleDelete = async (id: number) => {
    Modal.confirm({
      title: '确认删除',
      content: '删除后不可恢复，是否继续？',
      onOk: async () => {
        await PageNameService.delete(id);
        message.success('删除成功');
        fetchData();
      },
    });
  };

  const columns: ColumnsType<PageNameItem> = [
    // TODO: 定义列
    { title: 'ID', dataIndex: 'id', width: 80 },
    { title: '创建时间', dataIndex: 'createdAt', width: 180 },
    {
      title: '操作',
      width: 160,
      render: (_, record) => (
        <Space>
          <Button type="link" size="small" onClick={() => handleEdit(record)}>
            编辑
          </Button>
          <Button type="link" size="small" danger onClick={() => handleDelete(record.id)}>
            删除
          </Button>
        </Space>
      ),
    },
  ];

  return (
    <div style={{ padding: 24 }}>
      <Space style={{ marginBottom: 16 }}>
        <Input
          placeholder="搜索关键词"
          prefix={<SearchOutlined />}
          value={keyword}
          onChange={(e) => {
            setKeyword(e.target.value);
            setPage(1);
          }}
          style={{ width: 300 }}
          allowClear
        />
        <Button type="primary" icon={<PlusOutlined />} onClick={handleCreate}>
          新增
        </Button>
      </Space>

      <Table<PageNameItem>
        rowKey="id"
        columns={columns}
        dataSource={data}
        loading={loading}
        pagination={{
          current: page,
          pageSize: PAGE_SIZE,
          total,
          showSizeChanger: false,
          showTotal: (t) => `共 ${t} 条`,
          onChange: setPage,
        }}
      />

      <Modal
        title={editingItem ? '编辑' : '新增'}
        open={modalVisible}
        onOk={handleSubmit}
        onCancel={() => setModalVisible(false)}
        destroyOnClose
      >
        <Form form={form} layout="vertical">
          {/* TODO: 添加表单项 */}
        </Form>
      </Modal>
    </div>
  );
};

export default PageNamePage;
