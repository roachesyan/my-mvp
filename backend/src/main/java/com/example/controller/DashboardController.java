package com.example.controller;

import com.example.common.ApiResponse;
import com.example.common.UserContext;
import com.example.service.DashboardService;
import com.example.vo.StatsVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Tag(name = "仪表盘", description = "统计数据")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/stats")
    @Operation(summary = "获取统计数据")
    public ApiResponse<StatsVO> stats() {
        UserContext.UserInfo user = UserContext.get();
        return ApiResponse.success(dashboardService.getStats(user.getUserId(), user.getRole()));
    }
}
