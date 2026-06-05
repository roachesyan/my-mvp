package com.example.common;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("JwtUtils 测试")
class JwtUtilsTest {

    private JwtUtils jwtUtils;

    @BeforeEach
    void setUp() {
        jwtUtils = new JwtUtils();
        ReflectionTestUtils.setField(jwtUtils, "secret", "test-secret-key-that-is-long-enough-for-hmac");
        ReflectionTestUtils.setField(jwtUtils, "expiration", 86400000L);
    }

    @Test
    @DisplayName("生成 token 后应能正确解析")
    void shouldGenerateAndParseToken() {
        String token = jwtUtils.generateToken(1L, "admin", "ADMIN");
        UserContext.UserInfo userInfo = jwtUtils.parseToken(token);

        assertThat(userInfo.getUserId()).isEqualTo(1L);
        assertThat(userInfo.getUsername()).isEqualTo("admin");
        assertThat(userInfo.getRole()).isEqualTo("ADMIN");
    }

    @Test
    @DisplayName("无效 token 应验证失败")
    void shouldReturnFalseForInvalidToken() {
        assertThat(jwtUtils.validateToken("invalid-token")).isFalse();
    }

    @Test
    @DisplayName("有效 token 应验证成功")
    void shouldReturnTrueForValidToken() {
        String token = jwtUtils.generateToken(1L, "admin", "ADMIN");
        assertThat(jwtUtils.validateToken(token)).isTrue();
    }
}
