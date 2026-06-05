package com.example.controller;

import com.example.common.ApiResponse;
import com.example.common.PageResult;
import com.example.common.UserContext;
import com.example.service.TrashService;
import com.example.vo.FileVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/trash")
@RequiredArgsConstructor
@Tag(name = "回收站", description = "回收站操作")
public class TrashController {

    private final TrashService trashService;

    @GetMapping
    @Operation(summary = "回收站文件列表")
    public ApiResponse<PageResult<FileVO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long userId = UserContext.get().getUserId();
        return ApiResponse.success(trashService.listTrash(userId, page, size));
    }

    @PostMapping("/{id}/restore")
    @Operation(summary = "恢复文件")
    public ApiResponse<Void> restore(@PathVariable Long id) {
        Long userId = UserContext.get().getUserId();
        trashService.restoreFile(userId, id);
        return ApiResponse.success(null, "恢复成功");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "永久删除文件")
    public ApiResponse<Void> permanentDelete(@PathVariable Long id) {
        Long userId = UserContext.get().getUserId();
        trashService.permanentDelete(userId, id);
        return ApiResponse.success(null, "已永久删除");
    }

    @DeleteMapping
    @Operation(summary = "清空回收站")
    public ApiResponse<Void> empty() {
        Long userId = UserContext.get().getUserId();
        trashService.emptyTrash(userId);
        return ApiResponse.success(null, "回收站已清空");
    }
}
