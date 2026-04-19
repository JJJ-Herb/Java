package com.exam.common;

import com.exam.security.ExamUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static ExamUserDetails currentUser() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        if (a == null || !(a.getPrincipal() instanceof ExamUserDetails)) {
            throw new BizException(401, "未登录");
        }
        return (ExamUserDetails) a.getPrincipal();
    }
}
