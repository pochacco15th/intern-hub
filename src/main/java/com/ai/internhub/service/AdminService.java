package com.ai.internhub.service;

import com.ai.internhub.common.BusinessException;
import com.ai.internhub.common.PageResult;
import com.ai.internhub.dto.UserVO;
import com.ai.internhub.entity.SysUser;
import com.ai.internhub.enums.Role;
import com.ai.internhub.mapper.SysUserMapper;
import com.ai.internhub.security.LoginUser;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/** 管理员业务：用户管理（岗位下线复用 JobService.offline） */
@Service
@RequiredArgsConstructor
public class AdminService {

    private final SysUserMapper sysUserMapper;

    public PageResult<UserVO> listUsers(String keyword, String role, long page, long size) {
        Page<SysUser> result = sysUserMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<SysUser>()
                        .like(StringUtils.hasText(keyword), SysUser::getUsername, keyword)
                        .eq(StringUtils.hasText(role), SysUser::getRole, role)
                        .orderByDesc(SysUser::getCreatedAt));
        List<UserVO> records = result.getRecords().stream().map(UserVO::from).toList();
        return new PageResult<>(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    public UserVO updateUserStatus(LoginUser loginUser, Long id, Integer status) {
        if (loginUser.getUserId().equals(id)) {
            throw BusinessException.badRequest("不能禁用自己");
        }
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }
        if (Role.ADMIN.name().equals(user.getRole()) && status == 0) {
            throw BusinessException.badRequest("不能禁用管理员账号");
        }
        user.setStatus(status);
        sysUserMapper.updateById(user);
        return UserVO.from(user);
    }
}
