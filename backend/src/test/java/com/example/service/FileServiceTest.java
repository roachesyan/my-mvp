package com.example.service;

import com.example.common.BusinessException;
import com.example.common.ErrorCode;
import com.example.dto.MoveFileRequest;
import com.example.entity.File;
import com.example.entity.Folder;
import com.example.mapper.FileMapper;
import com.example.mapper.FolderMapper;
import com.example.service.impl.FileServiceImpl;
import com.example.vo.FileVO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("FileService 测试")
class FileServiceTest {

    @Mock private FileMapper fileMapper;
    @Mock private FolderMapper folderMapper;
    @Mock private StorageService storageService;

    @InjectMocks
    private FileServiceImpl fileService;

    @Test
    @DisplayName("移动文件成功")
    void shouldMoveFile() {
        File file = File.builder().id(1L).userId(1L).folderId(null).status(1).build();
        when(fileMapper.selectById(1L)).thenReturn(file);
        when(folderMapper.selectById(2L)).thenReturn(new Folder());
        when(fileMapper.updateById(any())).thenReturn(1);

        MoveFileRequest request = new MoveFileRequest();
        request.setFolderId(2L);
        fileService.moveFile(1L, 1L, request);

        verify(fileMapper).updateById(argThat(f -> f.getFolderId().equals(2L)));
    }

    @Test
    @DisplayName("删除文件应设置 status=0 和 deletedAt")
    void shouldMarkAsDeleted() {
        File file = File.builder().id(1L).userId(1L).status(1).build();
        when(fileMapper.selectById(1L)).thenReturn(file);
        when(fileMapper.updateById(any())).thenReturn(1);

        fileService.deleteFile(1L, 1L);

        verify(fileMapper).updateById(argThat(f -> f.getStatus() == 0 && f.getDeletedAt() != null));
    }

    @Test
    @DisplayName("下载文件不存在应抛出 FILE_001")
    void shouldThrowWhenDownloadNotFound() {
        when(fileMapper.selectById(1L)).thenReturn(null);
        assertThatThrownBy(() -> fileService.downloadFile(1L, 1L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.FILE_001);
    }
}
