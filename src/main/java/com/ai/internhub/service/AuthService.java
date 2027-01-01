package com.ai.internhub.service;

import com.ai.internhub.common.BusinessException;
import com.ai.internhub.dto.LoginRequest;
import com.ai.internhub.dto.LoginResponse;
import com.ai.internhub.dto.RegisterRequest;
import com.ai.internhub.dto.UserVO;
import com.ai.internhub.entity.SysUser;
import com.ai.internhub.enums.Role;
import com.ai.internhub.mapper.SysUserMapper;
import com.ai.internhub.security.JwtUtil;
import com.ai.internhub.security.LoginUser;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/** 注册 / 登录业务 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public UserVO register(RegisterRequest request) {
        // 先查一遍给友好提示；并发情况下还有数据库唯一索引兜底
        Long count = sysUserMapper.selectCount(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, request.getUsername()));
        if (count > 0) {
            throw BusinessException.conflict("用户名已被注册");
        }
        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname() == null || request.getNickname().isBlank()
                ? request.getUsername() : request.getNickname());
        user.setEmail(request.getEmail());
        user.setRole(request.getRole());
        user.setStatus(1);
        try {
            sysUserMapper.insert(user);
        } catch (DuplicateKeyException e) {
            throw BusinessException.conflict("用户名已被注册");
        }
        return UserVO.from(user);
    }

    public LoginResponse login(LoginRequest request) {
        SysUser user = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, request.getUsername()));
        // 用户不存在和密码错误返回同一句提示，避免被用来枚举账号
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw BusinessException.unauthorized("用户名或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() == 0) {
            throw BusinessException.forbidden("账号已被禁用，请联系管理员");
        }
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), Role.valueOf(user.getRole()));
        return new LoginResponse(token, UserVO.from(user));
    }

    public UserVO me(LoginUser loginUser) {
        SysUser user = sysUserMapper.selectById(loginUser.getUserId());
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }
        return UserVO.from(user);
    }
}
