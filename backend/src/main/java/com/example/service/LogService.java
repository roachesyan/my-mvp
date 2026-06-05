package com.example.service;

import com.example.common.PageResult;
import com.example.vo.LogVO;

public interface LogService {

    PageResult<LogVO> listLogs(int page, int size, String action,
                               String startDate, String endDate);

    void log(Long userId, String action, String targetType,
             Long targetId, String detail, String ip);
}
