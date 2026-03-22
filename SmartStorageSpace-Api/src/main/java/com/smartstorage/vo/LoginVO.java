package com.smartstorage.vo;

import com.smartstorage.entity.User;
import lombok.Data;

@Data
public class LoginVO {
    private String token;
    private User user;
}
