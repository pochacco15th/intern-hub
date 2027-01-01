-- InternHub 数据库初始化脚本
-- 在 DataGrip 或 MySQL 命令行中执行本文件（docker-compose 会自动执行）

CREATE DATABASE IF NOT EXISTS intern_hub DEFAULT CHARACTER SET utf8mb4;
USE intern_hub;

-- 用户表：学生 / 企业 / 管理员用 role 区分
CREATE TABLE IF NOT EXISTS sys_user (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    username    VARCHAR(50)  NOT NULL UNIQUE COMMENT '登录账号',
    password    VARCHAR(100) NOT NULL COMMENT 'BCrypt 加密后的密码',
    nickname    VARCHAR(50)  DEFAULT NULL,
    email       VARCHAR(100) DEFAULT NULL,
    role        VARCHAR(20)  NOT NULL DEFAULT 'STUDENT' COMMENT 'STUDENT/COMPANY/ADMIN',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '1正常 0禁用',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除'
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户表';

-- 预置管理员账号：admin / admin123（下面是 BCrypt 哈希，上线后务必修改密码）
INSERT INTO sys_user (username, password, nickname, role)
VALUES ('admin', '$2b$10$mUBEeuhS8.G86jwxi2XJNuzfCZ3mRZvIwM3lYvffA95Po3BeuPyOm', '管理员', 'ADMIN')
ON DUPLICATE KEY UPDATE username = username;

-- 企业表
CREATE TABLE IF NOT EXISTS company (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id     BIGINT       NOT NULL COMMENT '关联 sys_user.id',
    name        VARCHAR(100) NOT NULL,
    industry    VARCHAR(50)  DEFAULT NULL,
    city        VARCHAR(50)  DEFAULT NULL,
    description TEXT,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted     TINYINT      NOT NULL DEFAULT 0,
    UNIQUE KEY uk_company_user (user_id) COMMENT '一个企业账号只能有一份企业资料',
    INDEX idx_company_user (user_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '企业表';

-- 实习岗位表
CREATE TABLE IF NOT EXISTS job (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    company_id  BIGINT       NOT NULL,
    title       VARCHAR(100) NOT NULL COMMENT '岗位名称',
    category    VARCHAR(50)  DEFAULT NULL COMMENT '方向，如后端/前端/测试',
    city        VARCHAR(50)  DEFAULT NULL,
    salary_min  INT          DEFAULT NULL COMMENT '日薪下限（元/天）',
    salary_max  INT          DEFAULT NULL COMMENT '日薪上限（元/天）',
    description TEXT,
    requirement TEXT,
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '1在招 0下线',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted     TINYINT      NOT NULL DEFAULT 0,
    INDEX idx_job_company (company_id),
    INDEX idx_job_category_city (category, city)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '实习岗位表';

-- 简历表
CREATE TABLE IF NOT EXISTS resume (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id     BIGINT       NOT NULL,
    file_name   VARCHAR(200) NOT NULL,
    file_path   VARCHAR(500) NOT NULL,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted     TINYINT      NOT NULL DEFAULT 0,
    INDEX idx_resume_user (user_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '简历表';

-- 投递记录表：status 体现状态流转
-- APPLIED 已投递 -> VIEWED 已查看 -> INTERVIEW 面试中 -> OFFER 录用 / REJECTED 拒绝
-- WITHDRAWN 学生撤回（撤回后可重新投递同一岗位，复用这一行）
CREATE TABLE IF NOT EXISTS application (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id     BIGINT      NOT NULL COMMENT '投递的学生',
    job_id      BIGINT      NOT NULL,
    resume_id   BIGINT      DEFAULT NULL,
    status      VARCHAR(20) NOT NULL DEFAULT 'APPLIED' COMMENT 'APPLIED/VIEWED/INTERVIEW/OFFER/REJECTED/WITHDRAWN',
    created_at  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted     TINYINT     NOT NULL DEFAULT 0,
    UNIQUE KEY uk_user_job (user_id, job_id) COMMENT '同一岗位不能重复投递（数据库兜底）',
    INDEX idx_app_job (job_id),
    INDEX idx_app_status (status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '投递记录表';
