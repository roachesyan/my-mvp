package com.example.controller;

import com.example.common.ApiResponse;
import com.example.common.PageResult;
import com.example.dto.UserUpdateRequest;
import com.example.service.UserService;
import com.example.service.impl.OperationLogAspect.OpLog;
import com.example.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "用户管理", description = "管理员操作")
public class UserController {

    private final UserService userService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "用户列表（管理员）")
    public ApiResponse<PageResult<UserVO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String keyword) {
        return ApiResponse.success(userService.listUsers(page, size, keyword));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @OpLog(action = "UPDATE", targetType = "USER")
    @Operation(summary = "编辑用户（管理员）")
    public ApiResponse<UserVO> update(@PathVariable Long id,
                                       @Valid @RequestBody UserUpdateRequest request) {
        return ApiResponse.success(userService.updateUser(id, request), "更新成功");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @OpLog(action = "DELETE", targetType = "USER")
    @Operation(summary = "删除用户（管理员）")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        userService.deleteUser(id);
        return ApiResponse.success(null, "删除成功");
    }
}
