package com.smartstorage.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartstorage.entity.User;

public interface UserService {
    IPage<User> getUserList(Page<User> page, String keyword, Integer role, Integer status);
    User getUserById(Long userId);
    boolean updateUser(Long userId, User user);
    boolean updatePassword(Long userId, String oldPassword, String newPassword);
    boolean updateStatus(Long userId, Integer status);
}
