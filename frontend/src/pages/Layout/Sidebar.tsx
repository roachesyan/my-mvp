import React, { useEffect } from 'react';
import { Menu } from 'antd';
import {
  DashboardOutlined,
  PictureOutlined,
  DeleteOutlined,
  UserOutlined,
  FileTextOutlined,
  FolderOutlined,
} from '@ant-design/icons';
import { useNavigate, useLocation } from 'react-router-dom';
import { useSelector, useDispatch } from 'react-redux';
import type { RootState } from '@/store';
import { fetchFolders } from '@/store/folderSlice';
import { setCurrentFolder } from '@/store/fileSlice';
import type { FolderItem } from '@/types/folder';

function buildFolderTree(folders: FolderItem[]): (FolderItem & { children?: FolderItem[] })[] {
  const map = new Map<number, FolderItem & { children?: FolderItem[] }>();
  const root: (FolderItem & { children?: FolderItem[] })[] = [];
  folders.forEach((f) => map.set(f.id, { ...f }));
  map.forEach((f) => {
    if (f.parentId && map.has(f.parentId)) {
      const parent = map.get(f.parentId)!;
      if (!parent.children) parent.children = [];
      parent.children.push(f);
    } else {
      root.push(f);
    }
  });
  return root;
}

function folderToMenuItems(folders: (FolderItem & { children?: FolderItem[] })[]): NonNullable<Parameters<typeof Menu>[0]['items']> {
  return folders.map((f) => ({
    key: `folder-${f.id}`,
    icon: <FolderOutlined />,
    label: f.name,
    children: f.children ? folderToMenuItems(f.children) : undefined,
  }));
}

const Sidebar: React.FC = () => {
  const navigate = useNavigate();
  const location = useLocation();
  const dispatch = useDispatch();
  const user = useSelector((state: RootState) => state.auth.user);
  const folders = useSelector((state: RootState) => state.folder.items);

  useEffect(() => {
    dispatch(fetchFolders() as never);
  }, [dispatch]);

  const folderTree = buildFolderTree(folders);

  const menuItems: NonNullable<Parameters<typeof Menu>[0]['items']> = [
    { key: '/dashboard', icon: <DashboardOutlined />, label: '仪表盘' },
    { key: '/files', icon: <PictureOutlined />, label: '全部图片' },
    ...folderToMenuItems(folderTree),
    { key: '/trash', icon: <DeleteOutlined />, label: '回收站' },
    ...(user?.role === 'ADMIN' ? [
      { type: 'divider' as const },
      { key: '/users', icon: <UserOutlined />, label: '用户管理' },
      { key: '/logs', icon: <FileTextOutlined />, label: '操作日志' },
    ] : []),
  ];

  const handleMenuClick = ({ key }: { key: string }) => {
    if (key.startsWith('folder-')) {
      const folderId = parseInt(key.replace('folder-', ''));
      dispatch(setCurrentFolder(folderId));
      navigate('/files');
    } else {
      navigate(key);
    }
  };

  const selectedKey = location.pathname === '/files' && !location.search
    ? '/files'
    : location.pathname;

  return (
    <Menu
      mode="inline"
      selectedKeys={[selectedKey]}
      items={menuItems}
      onClick={handleMenuClick}
      style={{ height: '100%', borderRight: 0 }}
    />
  );
};

export default Sidebar;
