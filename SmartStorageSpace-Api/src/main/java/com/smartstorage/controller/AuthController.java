package com.smartstorage.controller;

import com.smartstorage.dto.LoginDTO;
import com.smartstorage.dto.RegisterDTO;
import com.smartstorage.entity.User;
import com.smartstorage.security.JwtTokenProvider;
import com.smartstorage.service.AuthService;
import com.smartstorage.vo.LoginVO;
import com.smartstorage.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody LoginDTO loginDTO) {
        LoginVO loginVO = authService.login(loginDTO);
        return Result.success(loginVO);
    }

    @PostMapping("/register")
    public Result<LoginVO> register(@RequestBody RegisterDTO registerDTO) {
        LoginVO loginVO = authService.register(registerDTO);
        return Result.success(loginVO);
    }

    @GetMapping("/info")
    public Result<User> getUserInfo(Authentication authentication) {
        Long userId = jwtTokenProvider.getUserIdFromToken(authentication.getCredentials().toString());
        User user = authService.getUserInfo(userId);
        return Result.success(user);
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success();
    }

    @PostMapping("/send-code")
    public Result<String> sendCode(@RequestBody Map<String, String> params) {
        return Result.success("验证码已发送", "验证码已发送");
    }

    @PostMapping("/reset-password")
    public Result<String> resetPassword(@RequestBody Map<String, String> params) {
        return Result.success("密码重置成功", "密码重置成功");
    }
}
