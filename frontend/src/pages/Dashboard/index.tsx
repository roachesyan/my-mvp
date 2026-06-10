import React, { useEffect, useState } from 'react';
import { Row, Col, Card, Typography, Table } from 'antd';
import { PictureOutlined, CloudServerOutlined, UploadOutlined } from '@ant-design/icons';
import { dashboardApi } from '@/services/dashboardApi';
import StatsCard from './StatsCard';
import type { StatsData } from '@/types/log';

const { Title } = Typography;

const formatSize = (bytes: number): string => {
  if (bytes < 1024) return bytes + ' B';
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB';
  if (bytes < 1024 * 1024 * 1024) return (bytes / (1024 * 1024)).toFixed(1) + ' MB';
  return (bytes / (1024 * 1024 * 1024)).toFixed(2) + ' GB';
};

const Dashboard: React.FC = () => {
  const [stats, setStats] = useState<StatsData | null>(null);

  useEffect(() => {
    dashboardApi.getStats().then(setStats);
  }, []);

  const topUserColumns = [
    { title: '用户', dataIndex: 'username', key: 'username' },
    { title: '昵称', dataIndex: 'nickname', key: 'nickname' },
    { title: '文件数', dataIndex: 'fileCount', key: 'fileCount' },
    { title: '存储用量', dataIndex: 'storageUsed', key: 'storageUsed', render: (v: number) => formatSize(v) },
  ];

  return (
    <div>
      <Title level={4}>仪表盘</Title>
      <Row gutter={[16, 16]}>
        <Col xs={24} sm={8}>
          <StatsCard title="总文件数" value={stats?.totalFiles ?? 0} prefix={<PictureOutlined />} />
        </Col>
        <Col xs={24} sm={8}>
          <StatsCard title="总存储用量" value={formatSize(stats?.totalStorage ?? 0)} prefix={<CloudServerOutlined />} />
        </Col>
        <Col xs={24} sm={8}>
          <StatsCard title="今日上传" value={stats?.todayUploads ?? 0} prefix={<UploadOutlined />} />
        </Col>
      </Row>

      {stats?.topUsers && stats.topUsers.length > 0 && (
        <Card title="存储用量 TOP 5" style={{ marginTop: 16 }}>
          <Table
            dataSource={stats.topUsers}
            columns={topUserColumns}
            rowKey="userId"
            pagination={false}
            size="small"
          />
        </Card>
      )}
    </div>
  );
};

export default Dashboard;
