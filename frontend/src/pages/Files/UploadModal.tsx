import React, { useState } from 'react';
import { Modal, Upload, Progress, Button, message } from 'antd';
import { InboxOutlined } from '@ant-design/icons';
import { fileApi } from '@/services/fileApi';

const { Dragger } = Upload;

interface UploadModalProps {
  visible: boolean;
  folderId: number | null;
  onClose: () => void;
}

const ALLOWED_TYPES = ['image/jpeg', 'image/png', 'image/gif', 'image/webp', 'image/bmp'];
const MAX_SIZE = 10 * 1024 * 1024;
const MAX_COUNT = 20;
const MAX_CONCURRENT = 3;

const UploadModal: React.FC<UploadModalProps> = ({ visible, folderId, onClose }) => {
  const [fileList, setFileList] = useState<File[]>([]);
  const [progresses, setProgresses] = useState<number[]>([]);
  const [statuses, setStatuses] = useState<('pending' | 'uploading' | 'done' | 'error')[]>([]);
  const [uploading, setUploading] = useState(false);

  const handleFiles = (files: File[]) => {
    const valid = files.filter((f) => {
      if (!ALLOWED_TYPES.includes(f.type)) {
        message.error(`${f.name} 类型不支持`);
        return false;
      }
      if (f.size > MAX_SIZE) {
        message.error(`${f.name} 超过 10MB`);
        return false;
      }
      return true;
    });
    if (fileList.length + valid.length > MAX_COUNT) {
      message.error(`最多上传 ${MAX_COUNT} 个文件`);
      return;
    }
    setFileList((prev) => [...prev, ...valid]);
    setProgresses((prev) => [...prev, ...valid.map(() => 0)]);
    setStatuses((prev) => [...prev, ...valid.map(() => 'pending' as const)]);
  };

  const startUpload = async () => {
    setUploading(true);
    const pending = fileList.filter((_, i) => statuses[i] !== 'done');
    let index = 0;

    const uploadNext = async (): Promise<void> => {
      if (index >= pending.length) return;
      const file = pending[index++];
      const fileIndex = fileList.indexOf(file);
      setStatuses((prev) => { const n = [...prev]; n[fileIndex] = 'uploading'; return n; });

      try {
        await fileApi.upload([file], folderId);
        setStatuses((prev) => { const n = [...prev]; n[fileIndex] = 'done'; return n; });
        setProgresses((prev) => { const n = [...prev]; n[fileIndex] = 100; return n; });
      } catch {
        setStatuses((prev) => { const n = [...prev]; n[fileIndex] = 'error'; return n; });
      } finally {
        await uploadNext();
      }
    };

    const workers = Array.from({ length: Math.min(MAX_CONCURRENT, pending.length) }, () => uploadNext());
    await Promise.all(workers);

    setUploading(false);
    message.success('上传完成');
  };

  const allDone = fileList.length > 0 && statuses.every((s) => s === 'done');

  return (
    <Modal
      title="上传图片"
      open={visible}
      onCancel={onClose}
      footer={null}
      width={600}
      destroyOnClose
    >
      {!uploading && !allDone && (
        <Dragger
          multiple
          showUploadList={false}
          beforeUpload={() => false}
          onChange={({ file }) => {
            if (file.originFileObj) handleFiles([file.originFileObj]);
          }}
        >
          <p><InboxOutlined style={{ fontSize: 48, color: '#1677ff' }} /></p>
          <p>点击或拖拽文件到此区域上传</p>
          <p style={{ color: '#999' }}>支持 JPG/PNG/GIF/WEBP/BMP，单文件最大 10MB</p>
        </Dragger>
      )}

      {fileList.length > 0 && (
        <div style={{ marginTop: 16, maxHeight: 300, overflowY: 'auto' }}>
          {fileList.map((f, i) => (
            <div key={f.name + i} style={{ display: 'flex', alignItems: 'center', marginBottom: 8 }}>
              <span style={{ flex: 1, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>{f.name}</span>
              {statuses[i] === 'uploading' && (
                <Progress percent={progresses[i]} size="small" style={{ width: 120 }} />
              )}
              {statuses[i] === 'done' && <span style={{ color: '#52c41a' }}>&#10003;</span>}
              {statuses[i] === 'error' && <span style={{ color: '#ff4d4f' }}>&#10007;</span>}
            </div>
          ))}
        </div>
      )}

      <div style={{ textAlign: 'right', marginTop: 16 }}>
        {allDone ? (
          <Button type="primary" onClick={onClose}>完成</Button>
        ) : (
          <Button type="primary" onClick={startUpload} loading={uploading} disabled={fileList.length === 0}>
            开始上传 ({fileList.length} 个文件)
          </Button>
        )}
      </div>
    </Modal>
  );
};

export default UploadModal;
