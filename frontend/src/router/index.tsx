import React, { lazy, Suspense } from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import { Spin } from 'antd';
import ProtectedRoute from '@/components/ProtectedRoute';

const Login = lazy(() => import('@/pages/Login'));
const Register = lazy(() => import('@/pages/Register'));
const Layout = lazy(() => import('@/pages/Layout'));
const Dashboard = lazy(() => import('@/pages/Dashboard'));
const Files = lazy(() => import('@/pages/Files'));
const Trash = lazy(() => import('@/pages/Trash'));
const Users = lazy(() => import('@/pages/Users'));
const Logs = lazy(() => import('@/pages/Logs'));

const Loading: React.FC = () => (
  <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', height: '100vh' }}>
    <Spin size="large" />
  </div>
);

const AppRouter: React.FC = () => {
  return (
    <Suspense fallback={<Loading />}>
      <Routes>
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />
        <Route path="/" element={<ProtectedRoute><Layout /></ProtectedRoute>}>
          <Route index element={<Navigate to="/files" replace />} />
          <Route path="dashboard" element={<Dashboard />} />
          <Route path="files" element={<Files />} />
          <Route path="trash" element={<Trash />} />
          <Route path="users" element={<ProtectedRoute requireAdmin><Users /></ProtectedRoute>} />
          <Route path="logs" element={<ProtectedRoute requireAdmin><Logs /></ProtectedRoute>} />
        </Route>
        <Route path="*" element={<Navigate to="/files" replace />} />
      </Routes>
    </Suspense>
  );
};

export default AppRouter;
