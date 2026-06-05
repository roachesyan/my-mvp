package com.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.BusinessException;
import com.example.common.ErrorCode;
import com.example.common.PageResult;
import com.example.dto.MoveFileRequest;
import com.example.entity.File;
import com.example.entity.Folder;
import com.example.mapper.FileMapper;
import com.example.mapper.FolderMapper;
import com.example.service.FileService;
import com.example.service.StorageService;
import com.example.vo.FileVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private final FileMapper fileMapper;
    private final FolderMapper folderMapper;
    private final StorageService storageService;

    private static final List<String> ALLOWED_TYPES = List.of(
            "jpg", "jpeg", "png", "gif", "webp", "bmp");
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    @Override
    @Transactional
    public List<FileVO> uploadFiles(Long userId, MultipartFile[] files, Long folderId) {
        if (folderId != null) {
            Folder folder = folderMapper.selectById(folderId);
            if (folder == null) {
                throw new BusinessException(ErrorCode.FOLDER_001);
            }
        }

        if (files.length > 20) {
            throw new BusinessException(ErrorCode.FILE_003, "单次最多上传 20 个文件");
        }

        List<FileVO> results = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        String year = String.valueOf(now.getYear());
        String month = String.format("%02d", now.getMonthValue());

        for (MultipartFile multipartFile : files) {
            if (multipartFile.isEmpty()) {
                throw new BusinessException(ErrorCode.FILE_004);
            }

            String originalName = multipartFile.getOriginalFilename();
            String ext = getExtension(originalName);
            if (!ALLOWED_TYPES.contains(ext.toLowerCase())) {
                throw new BusinessException(ErrorCode.FILE_002);
            }

            if (multipartFile.getSize() > MAX_FILE_SIZE) {
                throw new BusinessException(ErrorCode.FILE_003);
            }

            String storedName = UUID.randomUUID() + "." + ext;
            String relativePath = userId + "/" + year + "/" + month + "/" + storedName;

            storageService.store(multipartFile, relativePath);

            String thumbnailPath = storageService.generateThumbnail(relativePath, 200, 200);

            int width = 0, height = 0;
            try {
                Resource resource = storageService.load(relativePath);
                if (resource != null) {
                    BufferedImage image = ImageIO.read(resource.getInputStream());
                    if (image != null) {
                        width = image.getWidth();
                        height = image.getHeight();
                    }
                }
            } catch (IOException e) {
                log.warn("读取图片尺寸失败: {}", originalName);
            }

            File file = File.builder()
                    .folderId(folderId)
                    .userId(userId)
                    .originalName(originalName)
                    .storedName(storedName)
                    .filePath(relativePath)
                    .thumbnailPath(thumbnailPath)
                    .fileSize(multipartFile.getSize())
                    .mimeType(multipartFile.getContentType())
                    .width(width)
                    .height(height)
                    .status(1)
                    .build();
            fileMapper.insert(file);

            results.add(FileVO.from(file));
        }

        return results;
    }

    @Override
    public PageResult<FileVO> listFiles(Long userId, Long folderId, int page, int size,
                                         String sort, String order) {
        Page<File> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<File> wrapper = new LambdaQueryWrapper<File>()
                .eq(File::getUserId, userId)
                .eq(File::getStatus, 1);

        if (folderId != null) {
            wrapper.eq(File::getFolderId, folderId);
        } else {
            wrapper.isNull(File::getFolderId);
        }

        boolean isAsc = "asc".equalsIgnoreCase(order);
        switch (sort != null ? sort : "createdAt") {
            case "originalName" -> wrapper.orderBy(true, isAsc, File::getOriginalName);
            case "fileSize" -> wrapper.orderBy(true, isAsc, File::getFileSize);
            default -> wrapper.orderBy(true, isAsc, File::getCreatedAt);
        }

        Page<File> result = fileMapper.selectPage(pageParam, wrapper);
        return PageResult.of(result, FileVO::from);
    }

    @Override
    @Transactional
    public void moveFile(Long userId, Long fileId, MoveFileRequest request) {
        File file = fileMapper.selectById(fileId);
        if (file == null || !file.getUserId().equals(userId) || file.getStatus() != 1) {
            throw new BusinessException(ErrorCode.FILE_001);
        }

        if (request.getFolderId() != null) {
            Folder folder = folderMapper.selectById(request.getFolderId());
            if (folder == null) {
                throw new BusinessException(ErrorCode.FOLDER_001);
            }
        }

        file.setFolderId(request.getFolderId());
        fileMapper.updateById(file);
    }

    @Override
    @Transactional
    public void deleteFile(Long userId, Long fileId) {
        File file = fileMapper.selectById(fileId);
        if (file == null || !file.getUserId().equals(userId) || file.getStatus() != 1) {
            throw new BusinessException(ErrorCode.FILE_001);
        }

        file.setStatus(0);
        file.setDeletedAt(LocalDateTime.now());
        fileMapper.updateById(file);
    }

    @Override
    public Resource downloadFile(Long userId, Long fileId) {
        File file = fileMapper.selectById(fileId);
        if (file == null || file.getStatus() != 1) {
            throw new BusinessException(ErrorCode.FILE_001);
        }
        if (!file.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.SYS_003);
        }

        Resource resource = storageService.load(file.getFilePath());
        if (resource == null) {
            throw new BusinessException(ErrorCode.FILE_001, "文件不存在于磁盘");
        }
        return resource;
    }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf(".") + 1);
    }
}
