package com.example.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserUpdateRequest {

    @Size(max = 100, message = "昵称最长 100 字符")
    private String nickname;

    private String role;

    private Integer status;
}
