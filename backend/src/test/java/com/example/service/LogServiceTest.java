package com.example.service;

import com.example.entity.OperationLog;
import com.example.mapper.OperationLogMapper;
import com.example.mapper.UserMapper;
import com.example.service.impl.LogServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("LogService 测试")
class LogServiceTest {

    @Mock private OperationLogMapper logMapper;
    @Mock private UserMapper userMapper;

    @InjectMocks
    private LogServiceImpl logService;

    @Test
    @DisplayName("记录日志应插入 operation_log 表")
    void shouldInsertLog() {
        logService.log(1L, "UPLOAD", "FILE", 5L, "{\"fileName\":\"test.jpg\"}", "127.0.0.1");
        verify(logMapper).insert(any(OperationLog.class));
    }
}
