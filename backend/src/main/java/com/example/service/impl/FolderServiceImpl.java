package com.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.common.BusinessException;
import com.example.common.ErrorCode;
import com.example.dto.CreateFolderRequest;
import com.example.dto.RenameFolderRequest;
import com.example.entity.File;
import com.example.entity.Folder;
import com.example.mapper.FileMapper;
import com.example.mapper.FolderMapper;
import com.example.service.FolderService;
import com.example.vo.FolderVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FolderServiceImpl implements FolderService {

    private final FolderMapper folderMapper;
    private final FileMapper fileMapper;

    @Override
    public List<FolderVO> listFolders(Long userId, Long parentId) {
        LambdaQueryWrapper<Folder> wrapper = new LambdaQueryWrapper<Folder>()
                .eq(Folder::getUserId, userId)
                .orderByAsc(Folder::getName);

        List<Folder> folders = folderMapper.selectList(wrapper);
        return folders.stream().map(FolderVO::from).toList();
    }

    @Override
    @Transactional
    public FolderVO createFolder(Long userId, CreateFolderRequest request) {
        if (request.getParentId() != null) {
            Folder parent = folderMapper.selectById(request.getParentId());
            if (parent == null) {
                throw new BusinessException(ErrorCode.FOLDER_001);
            }
        }

        Long count = folderMapper.selectCount(
                new LambdaQueryWrapper<Folder>()
                        .eq(Folder::getUserId, userId)
                        .eq(Folder::getName, request.getName())
                        .eq(request.getParentId() != null, Folder::getParentId, request.getParentId())
                        .isNull(request.getParentId() == null, Folder::getParentId));
        if (count > 0) {
            throw new BusinessException(ErrorCode.FOLDER_002);
        }

        Folder folder = Folder.builder()
                .parentId(request.getParentId())
                .name(request.getName())
                .userId(userId)
                .build();
        folderMapper.insert(folder);

        return FolderVO.from(folder);
    }

    @Override
    @Transactional
    public FolderVO renameFolder(Long userId, Long folderId, RenameFolderRequest request) {
        Folder folder = folderMapper.selectById(folderId);
        if (folder == null || !folder.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FOLDER_001);
        }

        Long count = folderMapper.selectCount(
                new LambdaQueryWrapper<Folder>()
                        .eq(Folder::getUserId, userId)
                        .eq(Folder::getName, request.getName())
                        .ne(Folder::getId, folderId)
                        .eq(folder.getParentId() != null, Folder::getParentId, folder.getParentId())
                        .isNull(folder.getParentId() == null, Folder::getParentId));
        if (count > 0) {
            throw new BusinessException(ErrorCode.FOLDER_002);
        }

        folder.setName(request.getName());
        folderMapper.updateById(folder);

        return FolderVO.from(folder);
    }

    @Override
    @Transactional
    public void deleteFolder(Long userId, Long folderId) {
        Folder folder = folderMapper.selectById(folderId);
        if (folder == null || !folder.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FOLDER_001);
        }

        List<Long> allFolderIds = collectSubFolderIds(folderId);
        allFolderIds.add(folderId);

        for (Long fid : allFolderIds) {
            List<File> files = fileMapper.selectList(
                    new LambdaQueryWrapper<File>()
                            .eq(File::getFolderId, fid)
                            .eq(File::getStatus, 1));
            for (File f : files) {
                f.setStatus(0);
                f.setDeletedAt(LocalDateTime.now());
                fileMapper.updateById(f);
            }
        }

        for (Long fid : allFolderIds) {
            folderMapper.deleteById(fid);
        }
    }

    private List<Long> collectSubFolderIds(Long parentId) {
        List<Folder> children = folderMapper.selectList(
                new LambdaQueryWrapper<Folder>()
                        .eq(Folder::getParentId, parentId));
        if (children.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> ids = new ArrayList<>(children.stream().map(Folder::getId).toList());
        for (Long childId : new ArrayList<>(ids)) {
            ids.addAll(collectSubFolderIds(childId));
        }
        return ids;
    }
}
