package com.exam.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.exam.dto.LoginRequest;
import com.exam.dto.LoginResponse;
import com.exam.dto.CreateUserRequest;
import com.exam.dto.RegisterRequest;
import com.exam.entity.User;
import com.exam.entity.enums.UserRole;

public interface UserService extends IService<User> {

    LoginResponse login(LoginRequest request);

    LoginResponse register(RegisterRequest request);

    void createManagedUser(CreateUserRequest request);

    Page<User> pageManagedUsers(long current, long size, UserRole roleFilter);

    void disableUser(Long targetId, Long operatorId);
}
