package com.library.user.service;

import com.library.user.dto.LoginRequest;
import com.library.user.dto.RegisterRequest;
import com.library.user.dto.UserVO;

public interface UserService {
    UserVO register(RegisterRequest request);
    UserVO login(LoginRequest request);
    UserVO getById(Long id);
}
