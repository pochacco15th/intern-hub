package com.ai.internhub.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class JobRequest {

    @NotBlank(message = "岗位名称不能为空")
    @Size(max = 100, message = "岗位名称不能超过 100 个字符")
    private String title;

    private String category;
    private String city;

    @Min(value = 0, message = "日薪不能为负数")
    private Integer salaryMin;

    @Min(value = 0, message = "日薪不能为负数")
    private Integer salaryMax;

    private String description;
    private String requirement;
}
