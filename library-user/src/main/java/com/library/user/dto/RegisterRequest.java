package com.library.user.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

@Data
public class RegisterRequest {

    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;

    @Pattern(regexp = "READER|ADMIN", message = "角色只能为 READER 或 ADMIN")
    private String role;

    private String realName;
    private String phone;
    private String email;
}
