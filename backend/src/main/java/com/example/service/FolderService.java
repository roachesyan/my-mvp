package com.example.service;

import com.example.dto.CreateFolderRequest;
import com.example.dto.RenameFolderRequest;
import com.example.vo.FolderVO;

import java.util.List;

public interface FolderService {

    List<FolderVO> listFolders(Long userId, Long parentId);

    FolderVO createFolder(Long userId, CreateFolderRequest request);

    FolderVO renameFolder(Long userId, Long folderId, RenameFolderRequest request);

    void deleteFolder(Long userId, Long folderId);
}
