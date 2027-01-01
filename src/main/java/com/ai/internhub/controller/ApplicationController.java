package com.ai.internhub.controller;

import com.ai.internhub.common.PageResult;
import com.ai.internhub.common.Result;
import com.ai.internhub.dto.ApplicationVO;
import com.ai.internhub.dto.ApplyRequest;
import com.ai.internhub.dto.UpdateStatusRequest;
import com.ai.internhub.security.SecurityUtil;
import com.ai.internhub.service.ApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    /** 学生投递岗位 */
    @PreAuthorize("hasRole('STUDENT')")
    @PostMapping
    public Result<ApplicationVO> apply(@Valid @RequestBody ApplyRequest request) {
        return Result.success(applicationService.apply(SecurityUtil.currentUser(), request));
    }

    /** 我的投递记录 */
    @PreAuthorize("hasRole('STUDENT')")
    @GetMapping("/mine")
    public Result<PageResult<ApplicationVO>> mine(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size) {
        return Result.success(applicationService.myApplications(SecurityUtil.currentUser(), page, size));
    }

    /** 企业收到的投递 */
    @PreAuthorize("hasRole('COMPANY')")
    @GetMapping("/received")
    public Result<PageResult<ApplicationVO>> received(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size) {
        return Result.success(applicationService.receivedApplications(SecurityUtil.currentUser(), page, size));
    }

    /** 企业更新投递状态（校验状态流转合法性） */
    @PreAuthorize("hasRole('COMPANY')")
    @PutMapping("/{id}/status")
    public Result<ApplicationVO> updateStatus(@PathVariable Long id,
                                              @Valid @RequestBody UpdateStatusRequest request) {
        return Result.success(applicationService.updateStatus(
                SecurityUtil.currentUser(), id, request.getStatus()));
    }

    /** 学生撤回未处理的投递 */
    @PreAuthorize("hasRole('STUDENT')")
    @DeleteMapping("/{id}")
    public Result<Void> withdraw(@PathVariable Long id) {
        applicationService.withdraw(SecurityUtil.currentUser(), id);
        return Result.success();
    }
}
