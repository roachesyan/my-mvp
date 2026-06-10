import React, { useEffect } from 'react';
import { Modal, Form, Input, Select } from 'antd';
import type { UserItem } from '@/types/user';

interface UserFormProps {
  visible: boolean;
  user: UserItem | null;
  onOk: (values: { nickname?: string; role?: string; status?: number }) => void;
  onCancel: () => void;
}

const UserForm: React.FC<UserFormProps> = ({ visible, user, onOk, onCancel }) => {
  const [form] = Form.useForm();

  useEffect(() => {
    if (user) {
      form.setFieldsValue({
        nickname: user.nickname,
        role: user.role,
        status: user.status,
      });
    }
  }, [user, form]);

  return (
    <Modal
      title="编辑用户"
      open={visible}
      onOk={() => form.validateFields().then(onOk)}
      onCancel={() => { form.resetFields(); onCancel(); }}
      destroyOnClose
    >
      <Form form={form} layout="vertical">
        <Form.Item name="nickname" label="昵称">
          <Input />
        </Form.Item>
        <Form.Item name="role" label="角色">
          <Select>
            <Select.Option value="ADMIN">管理员</Select.Option>
            <Select.Option value="USER">普通用户</Select.Option>
          </Select>
        </Form.Item>
        <Form.Item name="status" label="状态">
          <Select>
            <Select.Option value={1}>启用</Select.Option>
            <Select.Option value={0}>禁用</Select.Option>
          </Select>
        </Form.Item>
      </Form>
    </Modal>
  );
};

export default UserForm;
