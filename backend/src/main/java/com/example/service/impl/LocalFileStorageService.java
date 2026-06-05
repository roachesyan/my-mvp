package com.example.service.impl;

import com.example.service.StorageService;
import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Slf4j
@Service
public class LocalFileStorageService implements StorageService {

    private final String uploadDir;
    private final String thumbnailDir;

    public LocalFileStorageService(
            @Value("${storage.upload-dir:./uploads}") String uploadDir,
            @Value("${storage.thumbnail-dir:./uploads/thumbnails}") String thumbnailDir) {
        this.uploadDir = uploadDir;
        this.thumbnailDir = thumbnailDir;
        ensureDirectoryExists(uploadDir);
        ensureDirectoryExists(thumbnailDir);
    }

    @Override
    public String store(MultipartFile file, String relativePath) {
        Path fullPath = Paths.get(uploadDir, relativePath);
        ensureDirectoryExists(fullPath.getParent().toString());

        try {
            file.transferTo(fullPath.toFile());
            return relativePath;
        } catch (IOException e) {
            log.error("文件存储失败: {}", relativePath, e);
            throw new RuntimeException("文件存储失败", e);
        }
    }

    @Override
    public Resource load(String filePath) {
        Path fullPath = Paths.get(uploadDir, filePath);
        File file = fullPath.toFile();
        if (!file.exists()) {
            return null;
        }
        return new FileSystemResource(file);
    }

    @Override
    public boolean delete(String filePath) {
        Path fullPath = Paths.get(uploadDir, filePath);
        try {
            return Files.deleteIfExists(fullPath);
        } catch (IOException e) {
            log.error("文件删除失败: {}", filePath, e);
            return false;
        }
    }

    @Override
    public String generateThumbnail(String filePath, int width, int height) {
        Path sourcePath = Paths.get(uploadDir, filePath);
        String filename = sourcePath.getFileName().toString();
        String thumbRelativePath = filename;
        Path thumbFullPath = Paths.get(thumbnailDir, thumbRelativePath);

        ensureDirectoryExists(thumbFullPath.getParent().toString());

        try {
            Thumbnails.of(sourcePath.toFile())
                    .size(width, height)
                    .keepAspectRatio(true)
                    .outputQuality(0.8)
                    .toFile(thumbFullPath.toFile());
            return thumbRelativePath;
        } catch (IOException e) {
            log.error("缩略图生成失败: {}", filePath, e);
            return null;
        }
    }

    private void ensureDirectoryExists(String dirPath) {
        File dir = new File(dirPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }
}
