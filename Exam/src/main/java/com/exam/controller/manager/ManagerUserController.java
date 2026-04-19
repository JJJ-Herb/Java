package com.exam.controller.manager;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.exam.common.Result;
import com.exam.common.SecurityUtils;
import com.exam.dto.CreateUserRequest;
import com.exam.dto.PageResult;
import com.exam.entity.User;
import com.exam.entity.enums.UserRole;
import com.exam.security.ExamUserDetails;
import com.exam.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/manager/users")
@RequiredArgsConstructor
public class ManagerUserController {

    private final UserService userService;

    @PostMapping
    public Result<Void> create(@Valid @RequestBody CreateUserRequest req) {
        ExamUserDetails op = SecurityUtils.currentUser();
        userService.createManagedUser(req);
        log.info("[用户管理] 经理创建账号 | operatorId={} | newUsername={} | role={}",
                op.getUserId(), req.getUsername(), req.getRole() != null ? req.getRole() : UserRole.EMPLOYEE);
        return Result.ok();
    }

    @GetMapping
    public Result<PageResult<User>> page(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) UserRole role) {
        SecurityUtils.currentUser();
        Page<User> p = userService.pageManagedUsers(current, size, role);
        log.debug("[用户管理] 分页查询用户 | current={} | size={} | roleFilter={} | total={}",
                current, size, role, p.getTotal());
        return Result.ok(new PageResult<>(p.getCurrent(), p.getSize(), p.getTotal(), p.getRecords()));
    }

    @DeleteMapping("/{id}")
    public Result<Void> disable(@PathVariable Long id) {
        ExamUserDetails u = SecurityUtils.currentUser();
        userService.disableUser(id, u.getUserId());
        log.info("[用户管理] 禁用用户 | operatorId={} | targetUserId={}", u.getUserId(), id);
        return Result.ok();
    }
}
