package com.example.common;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ApiResponse 测试")
class ApiResponseTest {

    @Test
    @DisplayName("成功响应应包含 data 和 success=true")
    void successShouldContainData() {
        ApiResponse<String> response = ApiResponse.success("hello");
        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getData()).isEqualTo("hello");
        assertThat(response.getError()).isNull();
        assertThat(response.getTimestamp()).isNotNull();
    }

    @Test
    @DisplayName("成功响应带消息")
    void successWithMessage() {
        ApiResponse<String> response = ApiResponse.success("ok", "操作成功");
        assertThat(response.getMessage()).isEqualTo("操作成功");
    }

    @Test
    @DisplayName("错误响应应包含 error 对象")
    void errorShouldContainErrorDetail() {
        ApiResponse<Void> response = ApiResponse.error(ErrorCode.AUTH_001);
        assertThat(response.isSuccess()).isFalse();
        assertThat(response.getData()).isNull();
        assertThat(response.getError().code()).isEqualTo("AUTH_001");
        assertThat(response.getError().message()).isEqualTo("未登录");
    }
}
