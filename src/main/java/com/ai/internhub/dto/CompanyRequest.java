package com.ai.internhub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CompanyRequest {

    @NotBlank(message = "企业名称不能为空")
    @Size(max = 100, message = "企业名称不能超过 100 个字符")
    private String name;

    private String industry;
    private String city;
    private String description;
}
