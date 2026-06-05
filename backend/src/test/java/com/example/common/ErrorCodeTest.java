package com.example.common;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ErrorCode 测试")
class ErrorCodeTest {

    @Test
    @DisplayName("每个错误码都应有对应的 HTTP 状态码和消息")
    void shouldHaveHttpStatusAndMessage() {
        for (ErrorCode code : ErrorCode.values()) {
            assertThat(code.getHttpStatus()).isGreaterThan(0);
            assertThat(code.getMessage()).isNotBlank();
        }
    }

    @Test
    @DisplayName("AUTH_001 应为 401 状态码")
    void auth001ShouldBe401() {
        assertThat(ErrorCode.AUTH_001.getHttpStatus()).isEqualTo(401);
        assertThat(ErrorCode.AUTH_001.getMessage()).isEqualTo("未登录");
    }

    @Test
    @DisplayName("USER_001 应为 409 状态码")
    void user001ShouldBe409() {
        assertThat(ErrorCode.USER_001.getHttpStatus()).isEqualTo(409);
    }
}
