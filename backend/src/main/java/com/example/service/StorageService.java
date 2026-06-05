package com.example.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface StorageService {

    String store(MultipartFile file, String relativePath);

    Resource load(String filePath);

    boolean delete(String filePath);

    String generateThumbnail(String filePath, int width, int height);
}
