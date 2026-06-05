package com.example.service;

import com.example.common.BusinessException;
import com.example.common.ErrorCode;
import com.example.entity.File;
import com.example.mapper.FileMapper;
import com.example.mapper.FolderMapper;
import com.example.service.impl.TrashServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TrashService 测试")
class TrashServiceTest {

    @Mock private FileMapper fileMapper;
    @Mock private FolderMapper folderMapper;
    @Mock private StorageService storageService;

    @InjectMocks
    private TrashServiceImpl trashService;

    @Test
    @DisplayName("恢复文件时原文件夹不存在应设为根目录")
    void shouldRestoreToRootWhenFolderGone() {
        File file = File.builder().id(1L).userId(1L).folderId(99L).status(0)
                .deletedAt(LocalDateTime.now()).build();
        when(fileMapper.selectById(1L)).thenReturn(file);
        when(folderMapper.selectById(99L)).thenReturn(null);
        when(fileMapper.updateById(any())).thenReturn(1);

        trashService.restoreFile(1L, 1L);

        verify(fileMapper).updateById(argThat(f ->
                f.getStatus() == 1 && f.getDeletedAt() == null && f.getFolderId() == null));
    }

    @Test
    @DisplayName("恢复不存在的文件应抛出 TRASH_001")
    void shouldThrowWhenRestoreNonExistent() {
        when(fileMapper.selectById(999L)).thenReturn(null);
        assertThatThrownBy(() -> trashService.restoreFile(1L, 999L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.TRASH_001);
    }

    @Test
    @DisplayName("永久删除应删除磁盘文件和数据库记录")
    void shouldDeleteDiskAndDbOnPermanentDelete() {
        File file = File.builder().id(1L).userId(1L).status(0)
                .filePath("1/2026/06/uuid.jpg").thumbnailPath("uuid.jpg").build();
        when(fileMapper.selectById(1L)).thenReturn(file);
        when(storageService.delete(any())).thenReturn(true);
        when(fileMapper.deleteById(1L)).thenReturn(1);

        trashService.permanentDelete(1L, 1L);

        verify(storageService, times(2)).delete(any());
        verify(fileMapper).deleteById(1L);
    }

    @Test
    @DisplayName("清空回收站应删除所有已标记文件")
    void shouldDeleteAllOnEmpty() {
        File f1 = File.builder().id(1L).filePath("a.jpg").thumbnailPath("a.jpg").build();
        File f2 = File.builder().id(2L).filePath("b.jpg").thumbnailPath(null).build();
        when(fileMapper.selectList(any())).thenReturn(List.of(f1, f2));
        when(storageService.delete(any())).thenReturn(true);

        trashService.emptyTrash(1L);

        verify(fileMapper, times(2)).deleteById(anyLong());
        verify(storageService, times(3)).delete(any());
    }
}
