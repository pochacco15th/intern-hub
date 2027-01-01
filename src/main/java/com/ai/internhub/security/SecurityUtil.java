package com.ai.internhub.security;

import com.ai.internhub.common.BusinessException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/** 从 SecurityContext 里取当前登录用户的小工具 */
public final class SecurityUtil {

    private SecurityUtil() {
    }

    public static LoginUser currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof LoginUser loginUser)) {
            throw BusinessException.unauthorized("请先登录");
        }
        return loginUser;
    }
}
