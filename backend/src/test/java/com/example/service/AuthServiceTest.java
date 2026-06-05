package com.example.service;

import com.example.common.BusinessException;
import com.example.common.ErrorCode;
import com.example.common.JwtUtils;
import com.example.dto.LoginRequest;
import com.example.dto.RegisterRequest;
import com.example.entity.User;
import com.example.mapper.UserMapper;
import com.example.service.impl.AuthServiceImpl;
import com.example.vo.LoginVO;
import com.example.vo.UserVO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService 测试")
class AuthServiceTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtils jwtUtils;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    @DisplayName("注册时用户名已存在应抛出 USER_001")
    void shouldThrowWhenUsernameExists() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("admin");
        request.setPassword("123456");

        when(userMapper.selectCount(any())).thenReturn(1L);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.USER_001);
    }

    @Test
    @DisplayName("第一个注册的用户应为 ADMIN")
    void firstUserShouldBeAdmin() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("admin");
        request.setPassword("123456");

        when(userMapper.selectCount(any())).thenReturn(0L);
        when(passwordEncoder.encode("123456")).thenReturn("$2a$10$hashed");
        when(userMapper.insert(any(User.class))).thenReturn(1);

        UserVO result = authService.register(request);

        assertThat(result).isNotNull();
        verify(userMapper).insert(argThat(user -> "ADMIN".equals(user.getRole())));
    }

    @Test
    @DisplayName("登录成功应返回 token 和用户信息")
    void shouldReturnTokenOnLogin() {
        LoginRequest request = new LoginRequest();
        request.setUsername("admin");
        request.setPassword("123456");

        User user = User.builder()
                .id(1L).username("admin")
                .password("$2a$10$hashed").role("ADMIN").status(1)
                .build();

        when(userMapper.selectOne(any())).thenReturn(user);
        when(passwordEncoder.matches("123456", "$2a$10$hashed")).thenReturn(true);
        when(jwtUtils.generateToken(1L, "admin", "ADMIN")).thenReturn("jwt-token");

        LoginVO result = authService.login(request);

        assertThat(result.getToken()).isEqualTo("jwt-token");
        assertThat(result.getUser().getUsername()).isEqualTo("admin");
    }

    @Test
    @DisplayName("登录密码错误应抛出 AUTH_003")
    void shouldThrowWhenPasswordWrong() {
        LoginRequest request = new LoginRequest();
        request.setUsername("admin");
        request.setPassword("wrong");

        User user = User.builder()
                .id(1L).username("admin")
                .password("$2a$10$hashed").status(1)
                .build();

        when(userMapper.selectOne(any())).thenReturn(user);
        when(passwordEncoder.matches("wrong", "$2a$10$hashed")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.AUTH_003);
    }
}
