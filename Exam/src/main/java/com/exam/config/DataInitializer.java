package com.exam.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.exam.entity.User;
import com.exam.entity.enums.UserRole;
import com.exam.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        Long n = userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getUsername, "admin"));
        if (n != null && n > 0) {
            log.debug("[启动] 默认经理账号已存在，跳过初始化");
            return;
        }
        User u = new User();
        u.setUsername("admin");
        u.setPassword(passwordEncoder.encode("admin123"));
        u.setRealName("默认经理");
        u.setRole(UserRole.MANAGER);
        u.setStatus(1);
        userMapper.insert(u);
        log.info("[启动] 已创建默认经理账号 | username=admin | userId={} | 请尽快修改默认密码", u.getId());
    }
}
