package com.example.service;

import com.example.common.BusinessException;
import com.example.common.ErrorCode;
import com.example.dto.UserUpdateRequest;
import com.example.entity.User;
import com.example.mapper.UserMapper;
import com.example.service.impl.UserServiceImpl;
import com.example.vo.UserVO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService 测试")
class UserServiceTest {

    @Mock private UserMapper userMapper;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    @DisplayName("编辑不存在用户应抛出 USER_002")
    void shouldThrowWhenUpdateNonExistent() {
        when(userMapper.selectById(999L)).thenReturn(null);

        UserUpdateRequest request = new UserUpdateRequest();
        request.setNickname("new");

        assertThatThrownBy(() -> userService.updateUser(999L, request))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.USER_002);
    }

    @Test
    @DisplayName("编辑用户信息成功")
    void shouldUpdateUser() {
        User user = User.builder()
                .id(1L).username("user1").nickname("旧昵称").role("USER").status(1)
                .build();
        when(userMapper.selectById(1L)).thenReturn(user);
        when(userMapper.updateById(any())).thenReturn(1);

        UserUpdateRequest request = new UserUpdateRequest();
        request.setNickname("新昵称");
        request.setRole("ADMIN");

        UserVO result = userService.updateUser(1L, request);

        assertThat(result).isNotNull();
        verify(userMapper).updateById(argThat(u ->
                "新昵称".equals(u.getNickname()) && "ADMIN".equals(u.getRole())));
    }
}
