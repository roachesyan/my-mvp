package com.example.service;

import com.example.entity.File;
import com.example.entity.User;
import com.example.mapper.FileMapper;
import com.example.mapper.UserMapper;
import com.example.service.impl.DashboardServiceImpl;
import com.example.vo.StatsVO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("DashboardService 测试")
class DashboardServiceTest {

    @Mock private FileMapper fileMapper;
    @Mock private UserMapper userMapper;

    @InjectMocks
    private DashboardServiceImpl dashboardService;

    @Test
    @DisplayName("普通用户只能看到自己的统计")
    void shouldReturnUserStats() {
        when(fileMapper.selectList(any())).thenReturn(List.of(
                File.builder().fileSize(1024L).userId(1L).build()
        ));
        when(fileMapper.selectCount(any())).thenReturn(10L);

        StatsVO stats = dashboardService.getStats(1L, "USER");

        assertThat(stats.getTotalFiles()).isEqualTo(1L);
        assertThat(stats.getTotalStorage()).isEqualTo(1024L);
        assertThat(stats.getTopUsers()).isNull();
    }

    @Test
    @DisplayName("管理员能看到所有统计")
    void shouldReturnAdminStats() {
        when(fileMapper.selectList(any())).thenReturn(Collections.emptyList());
        when(fileMapper.selectCount(any())).thenReturn(100L);

        StatsVO stats = dashboardService.getStats(1L, "ADMIN");

        assertThat(stats.getTopUsers()).isNotNull();
    }
}
