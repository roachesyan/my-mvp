package com.example.service;

import com.example.vo.StatsVO;

public interface DashboardService {

    StatsVO getStats(Long userId, String role);
}
