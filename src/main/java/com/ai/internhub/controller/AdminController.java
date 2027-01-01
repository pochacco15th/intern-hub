package com.ai.internhub.controller;

import com.ai.internhub.common.PageResult;
import com.ai.internhub.common.Result;
import com.ai.internhub.dto.UpdateUserStatusRequest;
import com.ai.internhub.dto.UserVO;
import com.ai.internhub.security.SecurityUtil;
import com.ai.internhub.service.AdminService;
import com.ai.internhub.service.JobService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 管理员接口：整个 Controller 都要求 ADMIN 角色 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final JobService jobService;

    @GetMapping("/users")
    public Result<PageResult<UserVO>> users(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String role,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size) {
        return Result.success(adminService.listUsers(keyword, role, page, size));
    }

    /** 禁用（status=0）/ 启用（status=1）用户 */
    @PutMapping("/users/{id}/status")
    public Result<UserVO> updateUserStatus(@PathVariable Long id,
                                           @Valid @RequestBody UpdateUserStatusRequest request) {
        return Result.success(adminService.updateUserStatus(
                SecurityUtil.currentUser(), id, request.getStatus()));
    }

    /** 管理员下线任意岗位 */
    @DeleteMapping("/jobs/{id}")
    public Result<Void> offlineJob(@PathVariable Long id) {
        jobService.offline(SecurityUtil.currentUser(), id);
        return Result.success();
    }
}
