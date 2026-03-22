package com.smartstorage.service;

import com.smartstorage.dto.LoginDTO;
import com.smartstorage.dto.RegisterDTO;
import com.smartstorage.vo.LoginVO;

public interface AuthService {
    LoginVO login(LoginDTO loginDTO);
    LoginVO register(RegisterDTO registerDTO);
    com.smartstorage.entity.User getUserInfo(Long userId);
}
