-- ============================================================
-- 医院挂号管理系统 纯建表语句（MySQL 8.x / 9.x）
-- 仅包含建库 + 6 张表 DDL，不含样例数据
-- 完整版（含初始化数据）：hospital.sql
-- 用法：Navicat 新建查询 -> 粘贴本文件内容 -> 执行 / Ctrl+S 保存查询
-- ============================================================

CREATE DATABASE IF NOT EXISTS hospital DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE hospital;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS `appointment`;
DROP TABLE IF EXISTS `schedule`;
DROP TABLE IF EXISTS `doctor`;
DROP TABLE IF EXISTS `department`;
DROP TABLE IF EXISTS `notice`;
DROP TABLE IF EXISTS `user`;
SET FOREIGN_KEY_CHECKS = 1;

-- 1. 用户表（患者 / 医生 / 管理员，用 role 区分）
CREATE TABLE `user` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `username`    VARCHAR(50)  NOT NULL COMMENT '登录账号',
    `password`    VARCHAR(100) NOT NULL COMMENT '密码（BCrypt 哈希）',
    `name`        VARCHAR(50)  DEFAULT NULL COMMENT '真实姓名',
    `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    `role`        VARCHAR(20)  NOT NULL DEFAULT 'PATIENT' COMMENT '角色：PATIENT患者 / DOCTOR医生 / ADMIN管理员',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 2. 科室表
CREATE TABLE `department` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `dept_name`   VARCHAR(50)  NOT NULL COMMENT '科室名称',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '科室介绍',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='科室表';

-- 3. 医生表（关联登录账号 user、所属科室 department）
CREATE TABLE `doctor` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id`      BIGINT       NOT NULL COMMENT '关联用户表ID',
    `dept_id`      BIGINT       NOT NULL COMMENT '关联科室表ID',
    `title`        VARCHAR(50)  DEFAULT NULL COMMENT '职称：主任医师/副主任医师/主治医师等',
    `introduction` VARCHAR(500) DEFAULT NULL COMMENT '医生简介',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_doctor_user` (`user_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_dept_id` (`dept_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='医生表';

-- 4. 排班表（医生出诊时间与号源）
CREATE TABLE `schedule` (
    `id`         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `doctor_id`  BIGINT      NOT NULL COMMENT '关联医生表ID',
    `work_date`  DATE        NOT NULL COMMENT '出诊日期',
    `time_slot`  VARCHAR(10) NOT NULL COMMENT '时段：上午 / 下午',
    `total`      INT         NOT NULL DEFAULT 0 COMMENT '总号数',
    `remain`     INT         NOT NULL DEFAULT 0 COMMENT '剩余号数',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_doctor_date_slot` (`doctor_id`, `work_date`, `time_slot`),
    KEY `idx_doctor_id` (`doctor_id`),
    CONSTRAINT `chk_schedule_total`  CHECK (`total` >= 0),
    CONSTRAINT `chk_schedule_remain` CHECK (`remain` >= 0 AND `remain` <= `total`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='排班表';

-- 5. 挂号记录表（active_flag 为生成列，配合唯一索引防止同一患者重复挂同一排班）
CREATE TABLE `appointment` (
    `id`           BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `patient_id`   BIGINT      NOT NULL COMMENT '患者ID（关联 user.id）',
    `doctor_id`    BIGINT      NOT NULL COMMENT '医生ID（关联 doctor.id）',
    `schedule_id`  BIGINT      NOT NULL COMMENT '排班ID（关联 schedule.id）',
    `appoint_time` DATETIME    DEFAULT NULL COMMENT '预约时间',
    `status`       TINYINT     NOT NULL DEFAULT 0 COMMENT '状态：0待就诊 / 1已完成 / 2已取消',
    `active_flag`  TINYINT GENERATED ALWAYS AS (CASE WHEN `status` = 0 THEN 1 ELSE NULL END) STORED COMMENT '辅助列：待就诊=1，其余=NULL，用于唯一索引防重复挂号',
    `create_time`  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_patient_schedule_active` (`patient_id`, `schedule_id`, `active_flag`),
    KEY `idx_patient_id` (`patient_id`),
    KEY `idx_doctor_id` (`doctor_id`),
    KEY `idx_schedule_id` (`schedule_id`),
    CONSTRAINT `chk_appointment_status` CHECK (`status` IN (0, 1, 2))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='挂号记录表';

-- 6. 公告表
CREATE TABLE `notice` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `title`       VARCHAR(100) NOT NULL COMMENT '公告标题',
    `content`     TEXT         COMMENT '公告内容',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';