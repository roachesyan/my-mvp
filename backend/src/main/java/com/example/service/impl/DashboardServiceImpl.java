package com.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.entity.File;
import com.example.entity.User;
import com.example.mapper.FileMapper;
import com.example.mapper.UserMapper;
import com.example.service.DashboardService;
import com.example.vo.StatsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final FileMapper fileMapper;
    private final UserMapper userMapper;

    @Override
    public StatsVO getStats(Long userId, String role) {
        boolean isAdmin = "ADMIN".equals(role);

        List<File> allFiles = fileMapper.selectList(
                new LambdaQueryWrapper<File>()
                        .eq(File::getStatus, 1)
                        .eq(!isAdmin, File::getUserId, userId));

        long totalFiles = allFiles.size();
        long totalStorage = allFiles.stream().mapToLong(File::getFileSize).sum();

        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        Long todayUploads = fileMapper.selectCount(
                new LambdaQueryWrapper<File>()
                        .eq(File::getStatus, 1)
                        .eq(!isAdmin, File::getUserId, userId)
                        .ge(File::getCreatedAt, todayStart));

        StatsVO.StatsVOBuilder builder = StatsVO.builder()
                .totalFiles(totalFiles)
                .totalStorage(totalStorage)
                .todayUploads(todayUploads);

        if (isAdmin) {
            Long todayNewUsers = userMapper.selectCount(
                    new LambdaQueryWrapper<User>()
                            .ge(User::getCreatedAt, todayStart));
            builder.todayNewUsers(todayNewUsers);

            Map<Long, Long> userStorageMap = new LinkedHashMap<>();
            Map<Long, Long> userFileCountMap = new LinkedHashMap<>();
            List<File> allActiveFiles = fileMapper.selectList(
                    new LambdaQueryWrapper<File>().eq(File::getStatus, 1));
            for (File f : allActiveFiles) {
                userStorageMap.merge(f.getUserId(), f.getFileSize(), Long::sum);
                userFileCountMap.merge(f.getUserId(), 1L, Long::sum);
            }

            List<StatsVO.TopUser> topUsers = userStorageMap.entrySet().stream()
                    .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                    .limit(5)
                    .map(entry -> {
                        User user = userMapper.selectById(entry.getKey());
                        return StatsVO.TopUser.builder()
                                .userId(entry.getKey())
                                .username(user != null ? user.getUsername() : "unknown")
                                .nickname(user != null ? user.getNickname() : null)
                                .fileCount(userFileCountMap.getOrDefault(entry.getKey(), 0L))
                                .storageUsed(entry.getValue())
                                .build();
                    })
                    .toList();
            builder.topUsers(topUsers);
        }

        return builder.build();
    }
}
