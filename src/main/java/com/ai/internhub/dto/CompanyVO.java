package com.ai.internhub.dto;

import com.ai.internhub.entity.Company;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class CompanyVO implements Serializable {

    private Long id;
    private Long userId;
    private String name;
    private String industry;
    private String city;
    private String description;
    private LocalDateTime createdAt;

    public static CompanyVO from(Company company) {
        CompanyVO vo = new CompanyVO();
        vo.setId(company.getId());
        vo.setUserId(company.getUserId());
        vo.setName(company.getName());
        vo.setIndustry(company.getIndustry());
        vo.setCity(company.getCity());
        vo.setDescription(company.getDescription());
        vo.setCreatedAt(company.getCreatedAt());
        return vo;
    }
}
