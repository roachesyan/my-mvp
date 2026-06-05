package com.example.common;

import lombok.Getter;

@Getter
public enum ErrorCode {

    SYS_001(500, "内部错误"),
    SYS_003(403, "权限不足"),

    AUTH_001(401, "未登录"),
    AUTH_002(401, "Token 过期"),
    AUTH_003(400, "用户名或密码错误"),

    USER_001(409, "用户名已存在"),
    USER_002(404, "用户不存在"),

    FILE_001(404, "文件不存在"),
    FILE_002(400, "文件类型不支持"),
    FILE_003(400, "文件超限"),
    FILE_004(400, "上传文件为空"),

    FOLDER_001(404, "文件夹不存在"),
    FOLDER_002(409, "文件夹名称重复"),

    TRASH_001(404, "回收站文件不存在");

    private final int httpStatus;
    private final String message;

    ErrorCode(int httpStatus, String message) {
        this.httpStatus = httpStatus;
        this.message = message;
    }
}
