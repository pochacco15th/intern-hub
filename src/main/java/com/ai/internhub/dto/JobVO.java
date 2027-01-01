package com.ai.internhub.dto;

import com.ai.internhub.entity.Job;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/** 岗位返回对象：带上企业名称，前端不用再发一次请求 */
@Data
public class JobVO implements Serializable {

    private Long id;
    private Long companyId;
    private String companyName;
    private String title;
    private String category;
    private String city;
    private Integer salaryMin;
    private Integer salaryMax;
    private String description;
    private String requirement;
    private Integer status;
    private LocalDateTime createdAt;

    public static JobVO from(Job job, String companyName) {
        JobVO vo = new JobVO();
        vo.setId(job.getId());
        vo.setCompanyId(job.getCompanyId());
        vo.setCompanyName(companyName);
        vo.setTitle(job.getTitle());
        vo.setCategory(job.getCategory());
        vo.setCity(job.getCity());
        vo.setSalaryMin(job.getSalaryMin());
        vo.setSalaryMax(job.getSalaryMax());
        vo.setDescription(job.getDescription());
        vo.setRequirement(job.getRequirement());
        vo.setStatus(job.getStatus());
        vo.setCreatedAt(job.getCreatedAt());
        return vo;
    }
}
