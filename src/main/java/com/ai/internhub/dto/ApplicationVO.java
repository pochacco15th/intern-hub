package com.ai.internhub.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/** 投递记录返回对象：把岗位、企业、学生信息拼好一起返回 */
@Data
public class ApplicationVO implements Serializable {

    private Long id;
    private Long jobId;
    private String jobTitle;
    private String companyName;
    private Long studentId;
    private String studentNickname;
    private Long resumeId;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
