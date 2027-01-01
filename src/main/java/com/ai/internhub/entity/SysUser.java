package com.ai.internhub.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 用户表实体 */
@Data
@TableName("sys_user")
public class SysUser {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    /** BCrypt 哈希，绝不存明文 */
    private String password;
    private String nickname;
    private String email;
    /** STUDENT / COMPANY / ADMIN */
    private String role;
    /** 1 正常，0 禁用 */
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /** 逻辑删除：0 未删除，1 已删除（MyBatis-Plus 自动过滤） */
    @TableLogic
    private Integer deleted;
}
