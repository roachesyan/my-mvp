package com.example.controller;

import com.example.common.ApiResponse;
import com.example.common.PageResult;
import com.example.common.UserContext;
import com.example.dto.MoveFileRequest;
import com.example.service.FileService;
import com.example.service.impl.OperationLogAspect.OpLog;
import com.example.vo.FileVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
@Tag(name = "文件", description = "文件上传/列表/移动/删除/下载")
public class FileController {

    private final FileService fileService;

    @GetMapping
    @Operation(summary = "文件列表（分页）")
    public ApiResponse<PageResult<FileVO>> list(
            @RequestParam(required = false) Long folderId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sort,
            @RequestParam(defaultValue = "desc") String order) {
        Long userId = UserContext.get().getUserId();
        return ApiResponse.success(fileService.listFiles(userId, folderId, page, size, sort, order));
    }

    @PostMapping("/upload")
    @OpLog(action = "UPLOAD", targetType = "FILE")
    @Operation(summary = "上传文件")
    public ApiResponse<List<FileVO>> upload(
            @RequestParam("files") MultipartFile[] files,
            @RequestParam(required = false) Long folderId) {
        Long userId = UserContext.get().getUserId();
        return ApiResponse.success(fileService.uploadFiles(userId, files, folderId), "上传成功");
    }

    @PutMapping("/{id}/move")
    @OpLog(action = "MOVE", targetType = "FILE")
    @Operation(summary = "移动文件")
    public ApiResponse<Void> move(@PathVariable Long id,
                                   @RequestBody MoveFileRequest request) {
        Long userId = UserContext.get().getUserId();
        fileService.moveFile(userId, id, request);
        return ApiResponse.success(null, "移动成功");
    }

    @DeleteMapping("/{id}")
    @OpLog(action = "DELETE", targetType = "FILE")
    @Operation(summary = "删除文件（移入回收站）")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        Long userId = UserContext.get().getUserId();
        fileService.deleteFile(userId, id);
        return ApiResponse.success(null, "已移入回收站");
    }

    @GetMapping("/{id}/download")
    @Operation(summary = "下载文件")
    public ResponseEntity<Resource> download(@PathVariable Long id) {
        Long userId = UserContext.get().getUserId();
        Resource resource = fileService.downloadFile(userId, id);

        String filename = URLEncoder.encode(
                resource.getFilename() != null ? resource.getFilename() : "download",
                StandardCharsets.UTF_8);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }
}
