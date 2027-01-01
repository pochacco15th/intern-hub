package com.ai.internhub.controller;

import com.ai.internhub.common.PageResult;
import com.ai.internhub.common.Result;
import com.ai.internhub.dto.JobRequest;
import com.ai.internhub.dto.JobVO;
import com.ai.internhub.security.SecurityUtil;
import com.ai.internhub.service.JobService;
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

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    /** 公开岗位列表：?keyword=Java&category=后端&city=上海&page=1&size=10 */
    @GetMapping
    public Result<PageResult<JobVO>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String city,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size) {
        return Result.success(jobService.listPublic(keyword, category, city, page, size));
    }

    /** 热门岗位（缓存） */
    @GetMapping("/hot")
    public Result<List<JobVO>> hot() {
        return Result.success(jobService.hotJobs());
    }

    /** 企业查看自己发布的岗位 */
    @PreAuthorize("hasRole('COMPANY')")
    @GetMapping("/mine")
    public Result<PageResult<JobVO>> mine(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size) {
        return Result.success(jobService.myJobs(SecurityUtil.currentUser(), page, size));
    }

    /** 公开岗位详情（缓存） */
    @GetMapping("/{id}")
    public Result<JobVO> detail(@PathVariable Long id) {
        return Result.success(jobService.detail(id));
    }

    @PreAuthorize("hasRole('COMPANY')")
    @PostMapping
    public Result<JobVO> create(@Valid @RequestBody JobRequest request) {
        return Result.success(jobService.create(SecurityUtil.currentUser(), request));
    }

    @PreAuthorize("hasRole('COMPANY')")
    @PutMapping("/{id}")
    public Result<JobVO> update(@PathVariable Long id, @Valid @RequestBody JobRequest request) {
        return Result.success(jobService.update(SecurityUtil.currentUser(), id, request));
    }

    /** 下线岗位：企业下线自己的，管理员可下线任意岗位 */
    @PreAuthorize("hasAnyRole('COMPANY','ADMIN')")
    @DeleteMapping("/{id}")
    public Result<Void> offline(@PathVariable Long id) {
        jobService.offline(SecurityUtil.currentUser(), id);
        return Result.success();
    }
}
