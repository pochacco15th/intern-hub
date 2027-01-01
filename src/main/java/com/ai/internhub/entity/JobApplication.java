package com.ai.internhub.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 投递记录表实体（类名避开 Spring 的 Application） */
@Data
@TableName("application")
public class JobApplication {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long jobId;
    private Long resumeId;
    /** 见 ApplicationStatus 枚举 */
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /** 逻辑删除：0 未删除，1 已删除（MyBatis-Plus 自动过滤） */
    @TableLogic
    private Integer deleted;
}
