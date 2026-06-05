package com.example.controller;

import com.example.common.ApiResponse;
import com.example.common.UserContext;
import com.example.dto.CreateFolderRequest;
import com.example.dto.RenameFolderRequest;
import com.example.service.FolderService;
import com.example.service.impl.OperationLogAspect.OpLog;
import com.example.vo.FolderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/folders")
@RequiredArgsConstructor
@Tag(name = "文件夹", description = "文件夹 CRUD")
public class FolderController {

    private final FolderService folderService;

    @GetMapping
    @Operation(summary = "获取当前用户的文件夹列表")
    public ApiResponse<List<FolderVO>> list(@RequestParam(required = false) Long parentId) {
        Long userId = UserContext.get().getUserId();
        return ApiResponse.success(folderService.listFolders(userId, parentId));
    }

    @PostMapping
    @OpLog(action = "CREATE", targetType = "FOLDER")
    @Operation(summary = "创建文件夹")
    public ApiResponse<FolderVO> create(@Valid @RequestBody CreateFolderRequest request) {
        Long userId = UserContext.get().getUserId();
        return ApiResponse.success(folderService.createFolder(userId, request), "创建成功");
    }

    @PutMapping("/{id}")
    @OpLog(action = "RENAME", targetType = "FOLDER")
    @Operation(summary = "重命名文件夹")
    public ApiResponse<FolderVO> rename(@PathVariable Long id,
                                        @Valid @RequestBody RenameFolderRequest request) {
        Long userId = UserContext.get().getUserId();
        return ApiResponse.success(folderService.renameFolder(userId, id, request), "重命名成功");
    }

    @DeleteMapping("/{id}")
    @OpLog(action = "DELETE", targetType = "FOLDER")
    @Operation(summary = "删除文件夹")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        Long userId = UserContext.get().getUserId();
        folderService.deleteFolder(userId, id);
        return ApiResponse.success(null, "删除成功");
    }
}
