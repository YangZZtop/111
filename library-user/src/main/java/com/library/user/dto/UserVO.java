package com.library.user.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserVO {
    private Long id;
    private String username;
    private String role;
    private String realName;
    private String phone;
    private String email;
    private LocalDateTime createTime;
    /** 登录成功返回的简易令牌 */
    private String token;
}
