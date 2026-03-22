package com.smartstorage.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartstorage.dto.PasswordDTO;
import com.smartstorage.entity.User;
import com.smartstorage.security.JwtTokenProvider;
import com.smartstorage.service.UserService;
import com.smartstorage.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Map<String, Object>> getUserList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer role,
            @RequestParam(required = false) Integer status) {
        Page<User> pageParam = new Page<>(page, pageSize);
        IPage<User> userPage = userService.getUserList(pageParam, keyword, role, status);
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", userPage.getRecords());
        result.put("total", userPage.getTotal());
        return Result.success(result);
    }

    @GetMapping("/{userId}")
    public Result<User> getUserById(@PathVariable Long userId) {
        User user = userService.getUserById(userId);
        return Result.success(user);
    }

    @PutMapping("/{userId}")
    public Result<Void> updateUser(@PathVariable Long userId, @RequestBody User user) {
        boolean success = userService.updateUser(userId, user);
        return success ? Result.success() : Result.error("更新失败");
    }

    @PutMapping("/password")
    public Result<Void> changePassword(Authentication authentication, @RequestBody PasswordDTO passwordDTO) {
        Long userId = jwtTokenProvider.getUserIdFromToken(authentication.getCredentials().toString());
        boolean success = userService.updatePassword(userId, passwordDTO.getOldPassword(), passwordDTO.getNewPassword());
        return success ? Result.success() : Result.error("修改密码失败");
    }

    @PutMapping("/{userId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> updateUserStatus(@PathVariable Long userId, @RequestBody Map<String, Integer> body) {
        Integer status = body.get("status");
        boolean success = userService.updateStatus(userId, status);
        return success ? Result.success() : Result.error("更新状态失败");
    }
}
