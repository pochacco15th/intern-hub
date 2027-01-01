package com.ai.internhub.service;

import com.ai.internhub.common.BusinessException;
import com.ai.internhub.common.PageResult;
import com.ai.internhub.dto.ApplicationVO;
import com.ai.internhub.dto.ApplyRequest;
import com.ai.internhub.entity.Company;
import com.ai.internhub.entity.Job;
import com.ai.internhub.entity.JobApplication;
import com.ai.internhub.entity.Resume;
import com.ai.internhub.entity.SysUser;
import com.ai.internhub.enums.ApplicationStatus;
import com.ai.internhub.mapper.CompanyMapper;
import com.ai.internhub.mapper.JobApplicationMapper;
import com.ai.internhub.mapper.JobMapper;
import com.ai.internhub.mapper.ResumeMapper;
import com.ai.internhub.mapper.SysUserMapper;
import com.ai.internhub.security.LoginUser;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 投递业务：投递、防重复、状态流转、撤回。
 * 撤回用状态 WITHDRAWN 而不是删记录：这样撤回后重新投递可以复用同一行，
 * 不会撞上 (user_id, job_id) 唯一索引，还能保留投递历史。
 */
@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final JobApplicationMapper applicationMapper;
    private final JobMapper jobMapper;
    private final CompanyMapper companyMapper;
    private final ResumeMapper resumeMapper;
    private final SysUserMapper sysUserMapper;
    private final CompanyService companyService;

    @CacheEvict(cacheNames = "hotJobs", allEntries = true)
    public ApplicationVO apply(LoginUser loginUser, ApplyRequest request) {
        Job job = jobMapper.selectById(request.getJobId());
        if (job == null) {
            throw BusinessException.notFound("岗位不存在");
        }
        if (job.getStatus() == null || job.getStatus() == 0) {
            throw BusinessException.badRequest("该岗位已下线，不能投递");
        }
        if (request.getResumeId() != null) {
            Resume resume = resumeMapper.selectById(request.getResumeId());
            if (resume == null || !resume.getUserId().equals(loginUser.getUserId())) {
                throw BusinessException.badRequest("简历不存在或不属于你");
            }
        }
        JobApplication existing = applicationMapper.selectOne(new LambdaQueryWrapper<JobApplication>()
                .eq(JobApplication::getUserId, loginUser.getUserId())
                .eq(JobApplication::getJobId, request.getJobId()));
        if (existing != null) {
            if (!ApplicationStatus.WITHDRAWN.name().equals(existing.getStatus())) {
                throw BusinessException.conflict("你已经投递过这个岗位了");
            }
            // 之前撤回过：复用这一行，状态重置为已投递
            existing.setStatus(ApplicationStatus.APPLIED.name());
            existing.setResumeId(request.getResumeId());
            applicationMapper.updateById(existing);
            return toVO(existing);
        }
        JobApplication application = new JobApplication();
        application.setUserId(loginUser.getUserId());
        application.setJobId(request.getJobId());
        application.setResumeId(request.getResumeId());
        application.setStatus(ApplicationStatus.APPLIED.name());
        try {
            applicationMapper.insert(application);
        } catch (DuplicateKeyException e) {
            // 并发双击投递时业务校验可能同时通过，唯一索引做最后兜底
            throw BusinessException.conflict("你已经投递过这个岗位了");
        }
        return toVO(application);
    }

    public PageResult<ApplicationVO> myApplications(LoginUser loginUser, long page, long size) {
        Page<JobApplication> result = applicationMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<JobApplication>()
                        .eq(JobApplication::getUserId, loginUser.getUserId())
                        .orderByDesc(JobApplication::getCreatedAt));
        return toPageResult(result);
    }

    /** 企业收到的投递：先查自己全部岗位 id，再按岗位 id 查投递 */
    public PageResult<ApplicationVO> receivedApplications(LoginUser loginUser, long page, long size) {
        Company company = companyService.requireOwnCompany(loginUser);
        List<Long> jobIds = jobMapper.selectList(new LambdaQueryWrapper<Job>()
                        .eq(Job::getCompanyId, company.getId()))
                .stream().map(Job::getId).toList();
        if (jobIds.isEmpty()) {
            return new PageResult<>(List.of(), 0, page, size);
        }
        Page<JobApplication> result = applicationMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<JobApplication>()
                        .in(JobApplication::getJobId, jobIds)
                        .ne(JobApplication::getStatus, ApplicationStatus.WITHDRAWN.name())
                        .orderByDesc(JobApplication::getCreatedAt));
        return toPageResult(result);
    }

    /** 企业更新投递状态：只能改投到自己岗位的，且必须符合状态机流转规则 */
    public ApplicationVO updateStatus(LoginUser loginUser, Long id, String targetStatus) {
        JobApplication application = requireApplication(id);
        Company company = companyService.requireOwnCompany(loginUser);
        Job job = jobMapper.selectById(application.getJobId());
        if (job == null || !company.getId().equals(job.getCompanyId())) {
            throw BusinessException.forbidden("只能处理投递到自己岗位的记录");
        }
        ApplicationStatus current = ApplicationStatus.valueOf(application.getStatus());
        ApplicationStatus target = ApplicationStatus.valueOf(targetStatus);
        if (!current.canTransitionTo(target)) {
            throw BusinessException.badRequest(
                    "状态不能从 " + current + " 直接变成 " + target);
        }
        application.setStatus(target.name());
        applicationMapper.updateById(application);
        return toVO(application);
    }

    /** 学生撤回：只有企业还没处理（APPLIED）时才能撤回 */
    @CacheEvict(cacheNames = "hotJobs", allEntries = true)
    public void withdraw(LoginUser loginUser, Long id) {
        JobApplication application = requireApplication(id);
        if (!application.getUserId().equals(loginUser.getUserId())) {
            throw BusinessException.forbidden("只能撤回自己的投递");
        }
        if (!ApplicationStatus.APPLIED.name().equals(application.getStatus())) {
            throw BusinessException.badRequest("企业已经在处理了，不能撤回");
        }
        application.setStatus(ApplicationStatus.WITHDRAWN.name());
        applicationMapper.updateById(application);
    }

    private JobApplication requireApplication(Long id) {
        JobApplication application = applicationMapper.selectById(id);
        if (application == null) {
            throw BusinessException.notFound("投递记录不存在");
        }
        return application;
    }

    private PageResult<ApplicationVO> toPageResult(Page<JobApplication> page) {
        List<ApplicationVO> records = toVOList(page.getRecords());
        return new PageResult<>(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    private ApplicationVO toVO(JobApplication application) {
        return toVOList(List.of(application)).get(0);
    }

    /** 批量拼装岗位/企业/学生信息，避免 N+1 查询 */
    private List<ApplicationVO> toVOList(List<JobApplication> applications) {
        if (applications.isEmpty()) {
            return List.of();
        }
        Set<Long> jobIds = applications.stream().map(JobApplication::getJobId).collect(Collectors.toSet());
        Set<Long> userIds = applications.stream().map(JobApplication::getUserId).collect(Collectors.toSet());
        Map<Long, Job> jobMap = jobMapper.selectBatchIds(jobIds).stream()
                .collect(Collectors.toMap(Job::getId, j -> j, (a, b) -> a));
        Set<Long> companyIds = jobMap.values().stream().map(Job::getCompanyId).collect(Collectors.toSet());
        Map<Long, String> companyNames = companyIds.isEmpty() ? Map.of()
                : companyMapper.selectBatchIds(companyIds).stream()
                        .collect(Collectors.toMap(Company::getId, Company::getName, (a, b) -> a));
        Map<Long, String> nicknames = sysUserMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(SysUser::getId,
                        u -> u.getNickname() == null ? u.getUsername() : u.getNickname(), (a, b) -> a));

        return applications.stream().map(application -> {
            ApplicationVO vo = new ApplicationVO();
            Job job = jobMap.get(application.getJobId());
            vo.setId(application.getId());
            vo.setJobId(application.getJobId());
            vo.setJobTitle(job == null ? null : job.getTitle());
            vo.setCompanyName(job == null ? null : companyNames.get(job.getCompanyId()));
            vo.setStudentId(application.getUserId());
            vo.setStudentNickname(nicknames.get(application.getUserId()));
            vo.setResumeId(application.getResumeId());
            vo.setStatus(application.getStatus());
            vo.setCreatedAt(application.getCreatedAt());
            vo.setUpdatedAt(application.getUpdatedAt());
            return vo;
        }).toList();
    }
}
