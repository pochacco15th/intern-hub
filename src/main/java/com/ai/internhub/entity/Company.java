package com.ai.internhub.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 企业表实体 */
@Data
@TableName("company")
public class Company {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String name;
    private String industry;
    private String city;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /** 逻辑删除：0 未删除，1 已删除（MyBatis-Plus 自动过滤） */
    @TableLogic
    private Integer deleted;
}
