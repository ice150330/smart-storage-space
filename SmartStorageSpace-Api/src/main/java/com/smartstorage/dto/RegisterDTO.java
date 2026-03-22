package com.smartstorage.dto;

import lombok.Data;

@Data
public class RegisterDTO {
    private String username;
    private String password;
    private String realName;
    private String studentId;
    private String phone;
    private String email;
    private String verifyCode;
}
