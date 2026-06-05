package com.example.service;

import com.example.common.PageResult;
import com.example.vo.FileVO;

public interface TrashService {

    PageResult<FileVO> listTrash(Long userId, int page, int size);

    void restoreFile(Long userId, Long fileId);

    void permanentDelete(Long userId, Long fileId);

    void emptyTrash(Long userId);

    void cleanupExpired();
}
