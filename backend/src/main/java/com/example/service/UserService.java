package com.example.service;

import com.example.common.PageResult;
import com.example.dto.UserUpdateRequest;
import com.example.vo.UserVO;

public interface UserService {

    PageResult<UserVO> listUsers(int page, int size, String keyword);

    UserVO updateUser(Long id, UserUpdateRequest request);

    void deleteUser(Long id);
}
