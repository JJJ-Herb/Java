package com.exam.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.exam.common.BizException;
import com.exam.dto.CreateUserRequest;
import com.exam.dto.LoginRequest;
import com.exam.dto.LoginResponse;
import com.exam.dto.RegisterRequest;
import com.exam.entity.User;
import com.exam.entity.enums.UserRole;
import com.exam.mapper.UserMapper;
import com.exam.security.ExamUserDetails;
import com.exam.security.JwtService;
import com.exam.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public LoginResponse login(LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        ExamUserDetails ud = (ExamUserDetails) auth.getPrincipal();
        String token = jwtService.createToken(ud.getUserId(), ud.getRole());
        return new LoginResponse(
                token,
                ud.getUserId(),
                ud.getUsername(),
                ud.getUser().getRealName(),
                ud.getRole());
    }

    @Override
    public LoginResponse register(RegisterRequest request) {
        Long n = baseMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername()));
        if (n != null && n > 0) {
            throw new BizException("用户名已存在");
        }
        User u = new User();
        u.setUsername(request.getUsername());
        u.setPassword(passwordEncoder.encode(request.getPassword()));
        u.setRealName(request.getRealName() != null ? request.getRealName() : "");
        u.setRole(UserRole.EMPLOYEE);
        u.setStatus(1);
        save(u);
        log.info("[用户] 注册数据已写入 | userId={} | username={} | role=EMPLOYEE", u.getId(), u.getUsername());
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        ExamUserDetails ud = (ExamUserDetails) auth.getPrincipal();
        String token = jwtService.createToken(ud.getUserId(), ud.getRole());
        return new LoginResponse(
                token,
                ud.getUserId(),
                ud.getUsername(),
                ud.getUser().getRealName(),
                ud.getRole());
    }

    @Override
    public void createManagedUser(CreateUserRequest request) {
        Long n = baseMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername()));
        if (n != null && n > 0) {
            throw new BizException("用户名已存在");
        }
        UserRole role = request.getRole() != null ? request.getRole() : UserRole.EMPLOYEE;
        User u = new User();
        u.setUsername(request.getUsername());
        u.setPassword(passwordEncoder.encode(request.getPassword()));
        u.setRealName(request.getRealName() != null ? request.getRealName() : "");
        u.setRole(role);
        u.setStatus(1);
        save(u);
        log.info("[用户] 经理创建用户已落库 | userId={} | username={} | role={}", u.getId(), u.getUsername(), role);
    }

    @Override
    public Page<User> pageManagedUsers(long current, long size, UserRole roleFilter) {
        LambdaQueryWrapper<User> q = new LambdaQueryWrapper<User>()
                .eq(User::getStatus, 1)
                .in(User::getRole, UserRole.MANAGER, UserRole.EMPLOYEE);
        if (roleFilter != null) {
            q.eq(User::getRole, roleFilter);
        }
        q.orderByDesc(User::getId);
        return page(new Page<>(current, size), q);
    }

    @Override
    public void disableUser(Long targetId, Long operatorId) {
        if (targetId.equals(operatorId)) {
            throw new BizException("不能禁用自己的账号");
        }
        User target = getById(targetId);
        if (target == null) {
            throw new BizException("用户不存在");
        }
        if (target.getStatus() == null || target.getStatus() != 1) {
            throw new BizException("该账号已禁用");
        }
        if (target.getRole() == UserRole.MANAGER) {
            long activeManagers = count(new LambdaQueryWrapper<User>()
                    .eq(User::getRole, UserRole.MANAGER)
                    .eq(User::getStatus, 1));
            if (activeManagers <= 1) {
                throw new BizException("不能禁用最后一个经理账号");
            }
        }
        target.setStatus(0);
        updateById(target);
        log.info("[用户] 账号已禁用落库 | targetUserId={} | targetUsername={} | targetRole={} | operatorId={}",
                target.getId(), target.getUsername(), target.getRole(), operatorId);
    }
}
