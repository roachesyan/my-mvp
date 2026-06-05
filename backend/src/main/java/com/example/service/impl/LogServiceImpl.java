package com.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.PageResult;
import com.example.entity.OperationLog;
import com.example.entity.User;
import com.example.mapper.OperationLogMapper;
import com.example.mapper.UserMapper;
import com.example.service.LogService;
import com.example.vo.LogVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Service
@RequiredArgsConstructor
public class LogServiceImpl implements LogService {

    private final OperationLogMapper logMapper;
    private final UserMapper userMapper;

    @Override
    public PageResult<LogVO> listLogs(int page, int size, String action,
                                       String startDate, String endDate) {
        Page<OperationLog> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<OperationLog>()
                .orderByDesc(OperationLog::getCreatedAt);

        if (action != null && !action.isBlank()) {
            wrapper.eq(OperationLog::getAction, action);
        }
        if (startDate != null && !startDate.isBlank()) {
            LocalDateTime start = LocalDate.parse(startDate).atStartOfDay();
            wrapper.ge(OperationLog::getCreatedAt, start);
        }
        if (endDate != null && !endDate.isBlank()) {
            LocalDateTime end = LocalDate.parse(endDate).atTime(LocalTime.MAX);
            wrapper.le(OperationLog::getCreatedAt, end);
        }

        Page<OperationLog> result = logMapper.selectPage(pageParam, wrapper);
        return PageResult.of(result, logEntry -> {
            LogVO vo = LogVO.from(logEntry);
            if (logEntry.getUserId() != null) {
                User user = userMapper.selectById(logEntry.getUserId());
                if (user != null) {
                    vo.setUsername(user.getUsername());
                }
            }
            return vo;
        });
    }

    @Override
    public void log(Long userId, String action, String targetType,
                    Long targetId, String detail, String ip) {
        OperationLog log = OperationLog.builder()
                .userId(userId)
                .action(action)
                .targetType(targetType)
                .targetId(targetId)
                .detail(detail)
                .ip(ip)
                .build();
        logMapper.insert(log);
    }
}
