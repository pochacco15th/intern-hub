package com.ai.internhub.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ApplyRequest {

    @NotNull(message = "岗位 id 不能为空")
    private Long jobId;

    /** 简历可不传（无简历投递），传了必须是自己的简历 */
    private Long resumeId;
}
