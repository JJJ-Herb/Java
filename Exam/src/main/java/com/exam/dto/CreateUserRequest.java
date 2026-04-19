package com.exam.dto;

import com.exam.entity.enums.UserRole;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateUserRequest {
    @NotBlank
    private String username;
    @NotBlank
    private String password;
    private String realName;
    /** 可选，默认 EMPLOYEE；经理创建时可指定 MANAGER */
    private UserRole role;
}
