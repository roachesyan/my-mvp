import React from 'react';
import { Card, Statistic } from 'antd';
import type { ReactNode } from 'react';

interface StatsCardProps {
  title: string;
  value: number | string;
  suffix?: string;
  prefix?: ReactNode;
}

const StatsCard: React.FC<StatsCardProps> = ({ title, value, suffix, prefix }) => (
  <Card>
    <Statistic title={title} value={value} suffix={suffix} prefix={prefix} />
  </Card>
);

export default StatsCard;
