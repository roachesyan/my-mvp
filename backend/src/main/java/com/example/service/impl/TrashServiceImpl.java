package com.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.BusinessException;
import com.example.common.ErrorCode;
import com.example.common.PageResult;
import com.example.entity.File;
import com.example.entity.Folder;
import com.example.mapper.FileMapper;
import com.example.mapper.FolderMapper;
import com.example.service.StorageService;
import com.example.service.TrashService;
import com.example.vo.FileVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrashServiceImpl implements TrashService {

    private final FileMapper fileMapper;
    private final FolderMapper folderMapper;
    private final StorageService storageService;

    private static final int EXPIRE_DAYS = 30;

    @Override
    public PageResult<FileVO> listTrash(Long userId, int page, int size) {
        Page<File> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<File> wrapper = new LambdaQueryWrapper<File>()
                .eq(File::getUserId, userId)
                .eq(File::getStatus, 0)
                .orderByDesc(File::getDeletedAt);

        Page<File> result = fileMapper.selectPage(pageParam, wrapper);
        return PageResult.of(result, file -> {
            FileVO vo = FileVO.from(file);
            vo.setDeletedAt(file.getDeletedAt());
            if (file.getDeletedAt() != null) {
                long days = ChronoUnit.DAYS.between(file.getDeletedAt(), LocalDateTime.now());
                vo.setRemainDays((int) Math.max(0, EXPIRE_DAYS - days));
            }
            return vo;
        });
    }

    @Override
    @Transactional
    public void restoreFile(Long userId, Long fileId) {
        File file = fileMapper.selectById(fileId);
        if (file == null || !file.getUserId().equals(userId) || file.getStatus() != 0) {
            throw new BusinessException(ErrorCode.TRASH_001);
        }

        if (file.getFolderId() != null) {
            Folder folder = folderMapper.selectById(file.getFolderId());
            if (folder == null) {
                file.setFolderId(null);
            }
        }

        file.setStatus(1);
        file.setDeletedAt(null);
        fileMapper.updateById(file);
    }

    @Override
    @Transactional
    public void permanentDelete(Long userId, Long fileId) {
        File file = fileMapper.selectById(fileId);
        if (file == null || !file.getUserId().equals(userId) || file.getStatus() != 0) {
            throw new BusinessException(ErrorCode.TRASH_001);
        }

        storageService.delete(file.getFilePath());
        if (file.getThumbnailPath() != null) {
            storageService.delete(file.getThumbnailPath());
        }

        fileMapper.deleteById(fileId);
    }

    @Override
    @Transactional
    public void emptyTrash(Long userId) {
        List<File> files = fileMapper.selectList(
                new LambdaQueryWrapper<File>()
                        .eq(File::getUserId, userId)
                        .eq(File::getStatus, 0));

        for (File file : files) {
            storageService.delete(file.getFilePath());
            if (file.getThumbnailPath() != null) {
                storageService.delete(file.getThumbnailPath());
            }
            fileMapper.deleteById(file.getId());
        }
    }

    @Override
    @Scheduled(cron = "0 0 3 * * ?")
    @Transactional
    public void cleanupExpired() {
        LocalDateTime threshold = LocalDateTime.now().minusDays(EXPIRE_DAYS);
        List<File> expired = fileMapper.selectList(
                new LambdaQueryWrapper<File>()
                        .eq(File::getStatus, 0)
                        .lt(File::getDeletedAt, threshold));

        for (File file : expired) {
            storageService.delete(file.getFilePath());
            if (file.getThumbnailPath() != null) {
                storageService.delete(file.getThumbnailPath());
            }
            fileMapper.deleteById(file.getId());
        }

        if (!expired.isEmpty()) {
            log.info("自动清理了 {} 个过期回收站文件", expired.size());
        }
    }
}
