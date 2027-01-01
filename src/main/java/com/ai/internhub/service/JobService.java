package com.ai.internhub.service;

import com.ai.internhub.common.BusinessException;
import com.ai.internhub.common.PageResult;
import com.ai.internhub.dto.JobRequest;
import com.ai.internhub.dto.JobVO;
import com.ai.internhub.entity.Company;
import com.ai.internhub.entity.Job;
import com.ai.internhub.enums.Role;
import com.ai.internhub.mapper.CompanyMapper;
import com.ai.internhub.mapper.JobMapper;
import com.ai.internhub.security.LoginUser;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 岗位业务。
 * 岗位详情和热门列表读多写少，走 Spring Cache 缓存；
 * 发布/修改/下线时把相关缓存失效，保证数据一致。
 */
@Service
@RequiredArgsConstructor
public class JobService {

    private final JobMapper jobMapper;
    private final CompanyMapper companyMapper;
    private final CompanyService companyService;

    @CacheEvict(cacheNames = "hotJobs", allEntries = true)
    public JobVO create(LoginUser loginUser, JobRequest request) {
        Company company = companyService.requireOwnCompany(loginUser);
        checkSalary(request);
        Job job = new Job();
        job.setCompanyId(company.getId());
        job.setStatus(1);
        copy(request, job);
        jobMapper.insert(job);
        return JobVO.from(job, company.getName());
    }

    @Caching(evict = {
            @CacheEvict(cacheNames = "jobDetail", key = "#id"),
            @CacheEvict(cacheNames = "hotJobs", allEntries = true)
    })
    public JobVO update(LoginUser loginUser, Long id, JobRequest request) {
        Job job = requireJob(id);
        checkOwner(loginUser, job);
        checkSalary(request);
        copy(request, job);
        jobMapper.updateById(job);
        return JobVO.from(job, companyName(job.getCompanyId()));
    }

    /** 下线岗位（status=0），不是物理删除；企业只能下线自己的，管理员可下线任意岗位 */
    @Caching(evict = {
            @CacheEvict(cacheNames = "jobDetail", key = "#id"),
            @CacheEvict(cacheNames = "hotJobs", allEntries = true)
    })
    public void offline(LoginUser loginUser, Long id) {
        Job job = requireJob(id);
        if (loginUser.getRole() != Role.ADMIN) {
            checkOwner(loginUser, job);
        }
        job.setStatus(0);
        jobMapper.updateById(job);
    }

    /** 公开岗位列表：只看在招岗位，支持关键词/方向/城市筛选，按发布时间倒序分页 */
    public PageResult<JobVO> listPublic(String keyword, String category, String city,
                                        long page, long size) {
        LambdaQueryWrapper<Job> wrapper = new LambdaQueryWrapper<Job>()
                .eq(Job::getStatus, 1)
                .like(StringUtils.hasText(keyword), Job::getTitle, keyword)
                .eq(StringUtils.hasText(category), Job::getCategory, category)
                .eq(StringUtils.hasText(city), Job::getCity, city)
                .orderByDesc(Job::getCreatedAt);
        Page<Job> result = jobMapper.selectPage(new Page<>(page, size), wrapper);
        Map<Long, String> names = companyNames(result.getRecords());
        List<JobVO> records = result.getRecords().stream()
                .map(job -> JobVO.from(job, names.get(job.getCompanyId())))
                .toList();
        return new PageResult<>(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    /** 岗位详情走缓存：第二次访问直接从缓存拿，不查数据库 */
    @Cacheable(cacheNames = "jobDetail", key = "#id")
    public JobVO detail(Long id) {
        Job job = requireJob(id);
        return JobVO.from(job, companyName(job.getCompanyId()));
    }

    /** 热门岗位（按投递数排序）走缓存 */
    @Cacheable(cacheNames = "hotJobs")
    public List<JobVO> hotJobs() {
        List<Job> jobs = jobMapper.selectHotJobs();
        Map<Long, String> names = companyNames(jobs);
        return jobs.stream()
                .map(job -> JobVO.from(job, names.get(job.getCompanyId())))
                .toList();
    }

    /** 企业查看自己发布的全部岗位（含已下线） */
    public PageResult<JobVO> myJobs(LoginUser loginUser, long page, long size) {
        Company company = companyService.requireOwnCompany(loginUser);
        Page<Job> result = jobMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Job>()
                        .eq(Job::getCompanyId, company.getId())
                        .orderByDesc(Job::getCreatedAt));
        List<JobVO> records = result.getRecords().stream()
                .map(job -> JobVO.from(job, company.getName()))
                .toList();
        return new PageResult<>(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    public Job requireJob(Long id) {
        Job job = jobMapper.selectById(id);
        if (job == null) {
            throw BusinessException.notFound("岗位不存在");
        }
        return job;
    }

    private void checkOwner(LoginUser loginUser, Job job) {
        Company company = companyService.requireOwnCompany(loginUser);
        if (!company.getId().equals(job.getCompanyId())) {
            throw BusinessException.forbidden("只能操作自己发布的岗位");
        }
    }

    private void checkSalary(JobRequest request) {
        if (request.getSalaryMin() != null && request.getSalaryMax() != null
                && request.getSalaryMin() > request.getSalaryMax()) {
            throw BusinessException.badRequest("日薪下限不能大于上限");
        }
    }

    private void copy(JobRequest request, Job job) {
        job.setTitle(request.getTitle());
        job.setCategory(request.getCategory());
        job.setCity(request.getCity());
        job.setSalaryMin(request.getSalaryMin());
        job.setSalaryMax(request.getSalaryMax());
        job.setDescription(request.getDescription());
        job.setRequirement(request.getRequirement());
    }

    private String companyName(Long companyId) {
        Company company = companyMapper.selectById(companyId);
        return company == null ? null : company.getName();
    }

    /** 批量查企业名称，避免列表里每个岗位查一次数据库（N+1 问题） */
    private Map<Long, String> companyNames(List<Job> jobs) {
        Set<Long> companyIds = jobs.stream().map(Job::getCompanyId).collect(Collectors.toSet());
        if (companyIds.isEmpty()) {
            return Map.of();
        }
        return companyMapper.selectBatchIds(companyIds).stream()
                .collect(Collectors.toMap(Company::getId, Company::getName, (a, b) -> a));
    }
}
