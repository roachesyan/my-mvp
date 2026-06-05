package com.example.service;

import com.example.common.BusinessException;
import com.example.common.ErrorCode;
import com.example.dto.CreateFolderRequest;
import com.example.dto.RenameFolderRequest;
import com.example.entity.Folder;
import com.example.mapper.FileMapper;
import com.example.mapper.FolderMapper;
import com.example.service.impl.FolderServiceImpl;
import com.example.vo.FolderVO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("FolderService 测试")
class FolderServiceTest {

    @Mock
    private FolderMapper folderMapper;

    @Mock
    private FileMapper fileMapper;

    @InjectMocks
    private FolderServiceImpl folderService;

    @Test
    @DisplayName("创建文件夹时父文件夹不存在应抛出 FOLDER_001")
    void shouldThrowWhenParentNotFound() {
        CreateFolderRequest request = new CreateFolderRequest();
        request.setName("test");
        request.setParentId(999L);

        when(folderMapper.selectById(999L)).thenReturn(null);

        assertThatThrownBy(() -> folderService.createFolder(1L, request))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.FOLDER_001);
    }

    @Test
    @DisplayName("创建文件夹时同名应抛出 FOLDER_002")
    void shouldThrowWhenNameDuplicate() {
        CreateFolderRequest request = new CreateFolderRequest();
        request.setName("风景");
        request.setParentId(null);

        when(folderMapper.selectCount(any())).thenReturn(1L);

        assertThatThrownBy(() -> folderService.createFolder(1L, request))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.FOLDER_002);
    }

    @Test
    @DisplayName("创建根级文件夹成功")
    void shouldCreateRootFolder() {
        CreateFolderRequest request = new CreateFolderRequest();
        request.setName("风景");
        request.setParentId(null);

        when(folderMapper.selectCount(any())).thenReturn(0L);
        when(folderMapper.insert(any(Folder.class))).thenReturn(1);

        FolderVO result = folderService.createFolder(1L, request);

        assertThat(result).isNotNull();
        verify(folderMapper).insert(argThat(folder ->
                "风景".equals(folder.getName()) &&
                folder.getUserId().equals(1L)));
    }

    @Test
    @DisplayName("删除文件夹成功（无子文件和子文件夹）")
    void shouldDeleteFolderWithoutChildren() {
        Folder folder = Folder.builder()
                .id(1L).name("test").userId(1L).parentId(null)
                .build();
        when(folderMapper.selectById(1L)).thenReturn(folder);
        when(folderMapper.selectList(any())).thenReturn(Collections.emptyList());
        when(fileMapper.selectList(any())).thenReturn(Collections.emptyList());
        when(folderMapper.deleteById(1L)).thenReturn(1);

        folderService.deleteFolder(1L, 1L);

        verify(folderMapper).deleteById(1L);
    }
}
