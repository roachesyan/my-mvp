import React, { useEffect, useState } from 'react';
import { Modal, Tree } from 'antd';
import type { TreeProps } from 'antd';
import { folderApi } from '@/services/folderApi';
import type { FolderItem } from '@/types/folder';

interface MoveModalProps {
  fileId: number;
  onMove: (targetFolderId: number | null) => void;
  onCancel: () => void;
}

function buildTree(folders: FolderItem[]): TreeProps['treeData'] {
  const map = new Map<number, { data: FolderItem; children: NonNullable<TreeProps['treeData']> }>();
  const roots: NonNullable<TreeProps['treeData']> = [];

  folders.forEach((f) => map.set(f.id, { data: f, children: [] }));
  map.forEach((node) => {
    const item: NonNullable<TreeProps['treeData']>[number] = {
      key: node.data.id,
      title: node.data.name,
      children: node.children.length > 0 ? node.children : undefined,
    };
    if (node.data.parentId && map.has(node.data.parentId)) {
      map.get(node.data.parentId)!.children.push(item);
    } else {
      roots.push(item);
    }
  });

  return [
    { key: 'root', title: '根目录', children: roots.length > 0 ? roots : undefined },
  ];
}

const MoveModal: React.FC<MoveModalProps> = ({ onMove, onCancel }) => {
  const [folders, setFolders] = useState<FolderItem[]>([]);
  const [selected, setSelected] = useState<React.Key | null>('root');

  useEffect(() => {
    folderApi.list().then(setFolders);
  }, []);

  const handleOk = () => {
    const targetId = selected === 'root' ? null : (selected as number);
    onMove(targetId);
  };

  return (
    <Modal
      title="移动到文件夹"
      open
      onOk={handleOk}
      onCancel={onCancel}
    >
      <Tree
        treeData={buildTree(folders)}
        selectedKeys={selected ? [selected] : []}
        onSelect={(keys) => {
          if (keys.length > 0) setSelected(keys[0]);
        }}
        defaultExpandAll
      />
    </Modal>
  );
};

export default MoveModal;
