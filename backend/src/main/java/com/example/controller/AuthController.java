package com.example.controller;

import com.example.common.ApiResponse;
import com.example.common.UserContext;
import com.example.dto.LoginRequest;
import com.example.dto.RegisterRequest;
import com.example.service.AuthService;
import com.example.service.impl.OperationLogAspect.OpLog;
import com.example.vo.LoginVO;
import com.example.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "认证", description = "登录、注册、获取当前用户")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @OpLog(action = "CREATE", targetType = "USER")
    @Operation(summary = "用户注册")
    public ApiResponse<UserVO> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.success(authService.register(request), "注册成功");
    }

    @PostMapping("/login")
    @OpLog(action = "LOGIN", targetType = "USER")
    @Operation(summary = "用户登录")
    public ApiResponse<LoginVO> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success(authService.login(request), "登录成功");
    }

    @GetMapping("/me")
    @Operation(summary = "获取当前用户信息")
    public ApiResponse<UserVO> me() {
        Long userId = UserContext.get().getUserId();
        return ApiResponse.success(authService.getCurrentUser(userId));
    }
}
