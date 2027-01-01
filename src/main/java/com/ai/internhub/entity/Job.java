package com.ai.internhub.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 实习岗位表实体 */
@Data
@TableName("job")
public class Job {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long companyId;
    private String title;
    private String category;
    private String city;
    private Integer salaryMin;
    private Integer salaryMax;
    private String description;
    private String requirement;
    /** 1 在招，0 下线 */
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /** 逻辑删除：0 未删除，1 已删除（MyBatis-Plus 自动过滤） */
    @TableLogic
    private Integer deleted;
}
