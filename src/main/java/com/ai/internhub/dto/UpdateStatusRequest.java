package com.ai.internhub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class UpdateStatusRequest {

    @NotBlank(message = "目标状态不能为空")
    @Pattern(regexp = "VIEWED|INTERVIEW|OFFER|REJECTED",
            message = "企业只能把状态改成 VIEWED/INTERVIEW/OFFER/REJECTED")
    private String status;
}
