package com.example.service;

import com.example.common.PageResult;
import com.example.dto.MoveFileRequest;
import com.example.vo.FileVO;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface FileService {

    List<FileVO> uploadFiles(Long userId, MultipartFile[] files, Long folderId);

    PageResult<FileVO> listFiles(Long userId, Long folderId, int page, int size,
                                 String sort, String order);

    void moveFile(Long userId, Long fileId, MoveFileRequest request);

    void deleteFile(Long userId, Long fileId);

    Resource downloadFile(Long userId, Long fileId);
}
