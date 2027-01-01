package com.ai.internhub.security;

import com.ai.internhub.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 登录后存在 SecurityContext 里的当前用户信息。
 * 业务代码通过 SecurityUtil.currentUser() 拿到它，不用每次查数据库。
 */
@Data
@AllArgsConstructor
public class LoginUser {
    private Long userId;
    private String username;
    private Role role;
}
