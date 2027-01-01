package com.ai.internhub.dto;

import com.ai.internhub.entity.Resume;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class ResumeVO implements Serializable {

    private Long id;
    private String fileName;
    private LocalDateTime createdAt;

    public static ResumeVO from(Resume resume) {
        ResumeVO vo = new ResumeVO();
        vo.setId(resume.getId());
        vo.setFileName(resume.getFileName());
        vo.setCreatedAt(resume.getCreatedAt());
        return vo;
    }
}
