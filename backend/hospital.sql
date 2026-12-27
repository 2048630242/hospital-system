-- ============================================================
-- 医院挂号管理系统 建表 + 初始化脚本（MySQL 8.x / 9.x）
-- 字符集：utf8mb4
-- 用法：Navicat 中新建查询整段执行，或命令行：mysql -uroot -p < hospital.sql
-- 注意：会先 DROP 既有 6 张表，重建为空库并写入样例数据（仅开发环境使用）
--
-- 默认账号（密码已用 BCrypt 哈希存储，明文统一为 123456，仅用于开发环境）：
--   管理员  admin      / 123456
--   医生    doc_zhang  / 123456    （doc_li / doc_wang / doc_chen / doc_zhao 同密码）
--   患者    patient01  / 123456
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

-- ------------------------------------------------------------
-- 1. 用户表（患者 / 医生 / 管理员，用 role 区分）
-- ------------------------------------------------------------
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

-- ------------------------------------------------------------
-- 2. 科室表
-- ------------------------------------------------------------
CREATE TABLE `department` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `dept_name`   VARCHAR(50)  NOT NULL COMMENT '科室名称',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '科室介绍',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='科室表';

-- ------------------------------------------------------------
-- 3. 医生表（关联登录账号 user、所属科室 department）
-- ------------------------------------------------------------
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

-- ------------------------------------------------------------
-- 4. 排班表（医生出诊时间与号源）
-- ------------------------------------------------------------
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

-- ------------------------------------------------------------
-- 5. 挂号记录表（核心单据）
--    active_flag 为生成列：仅“待就诊(0)”时为 1，已完成/已取消为 NULL，
--    配合唯一索引 uk_patient_schedule_active 防止同一患者重复挂同一排班，
--    取消/完成后再挂不受影响（NULL 不参与唯一冲突）。
-- ------------------------------------------------------------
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

-- ------------------------------------------------------------
-- 6. 公告表
-- ------------------------------------------------------------
CREATE TABLE `notice` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `title`       VARCHAR(100) NOT NULL COMMENT '公告标题',
    `content`     TEXT         COMMENT '公告内容',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- ============================================================
-- 初始化样例数据（排班日期基于 CURDATE() 动态生成，任何时候重跑都有效）
-- ============================================================

-- 用户：1 管理员 + 5 医生 + 1 患者
INSERT INTO `user` (`id`, `username`, `password`, `name`, `phone`, `role`) VALUES
(1001, 'admin',     '$2a$10$bhxizA.94LtRsv1U1pHFc.Md/9xpA11OJKOUY0tb4wrWTCDqKJqbS', '系统管理员', NULL,         'ADMIN'),
(1002, 'doc_zhang', '$2a$10$bhxizA.94LtRsv1U1pHFc.Md/9xpA11OJKOUY0tb4wrWTCDqKJqbS', '张伟',       '13800001001', 'DOCTOR'),
(1003, 'doc_li',    '$2a$10$bhxizA.94LtRsv1U1pHFc.Md/9xpA11OJKOUY0tb4wrWTCDqKJqbS', '李静',       '13800001002', 'DOCTOR'),
(1004, 'doc_wang',  '$2a$10$bhxizA.94LtRsv1U1pHFc.Md/9xpA11OJKOUY0tb4wrWTCDqKJqbS', '王强',       '13800001003', 'DOCTOR'),
(1005, 'doc_chen',  '$2a$10$bhxizA.94LtRsv1U1pHFc.Md/9xpA11OJKOUY0tb4wrWTCDqKJqbS', '陈丽',       '13800001004', 'DOCTOR'),
(1006, 'doc_zhao',  '$2a$10$bhxizA.94LtRsv1U1pHFc.Md/9xpA11OJKOUY0tb4wrWTCDqKJqbS', '赵敏',       '13800001005', 'DOCTOR'),
(1007, 'patient01', '$2a$10$bhxizA.94LtRsv1U1pHFc.Md/9xpA11OJKOUY0tb4wrWTCDqKJqbS', '王小明',     '13800000001', 'PATIENT');

-- 科室
INSERT INTO `department` (`id`, `dept_name`, `description`) VALUES
(1, '内科', '诊治呼吸、消化、心血管等内科常见病与多发病。'),
(2, '外科', '开展普外、腹腔镜微创等外科手术治疗。'),
(3, '儿科', '诊治儿童常见病、多发病及生长发育问题。'),
(4, '骨科', '诊治骨折、关节损伤及颈腰椎疾病，提供手术与康复一体化治疗。');

-- 医生（user_id 对应上方用户）
INSERT INTO `doctor` (`id`, `user_id`, `dept_id`, `title`, `introduction`) VALUES
(1, 1002, 1, '主任医师',   '从事内科临床工作20余年，擅长高血压、冠心病、糖尿病等慢性病的诊治。'),
(2, 1003, 1, '副主任医师', '擅长呼吸系统疾病、慢性咳嗽及肺部感染的诊断与治疗。'),
(3, 1004, 2, '主治医师',   '擅长普外科常见手术及腹腔镜微创治疗。'),
(4, 1005, 3, '主任医师',   '从事儿科临床工作15年，擅长小儿呼吸道及消化道疾病。'),
(5, 1006, 4, '副主任医师', '擅长骨折复位、关节镜手术及颈腰椎疾病的综合治疗。');

-- 排班（work_date 为今天 +1~+3 天；1 号排班预留给下方样例挂号，remain 已扣 1）
INSERT INTO `schedule` (`id`, `doctor_id`, `work_date`, `time_slot`, `total`, `remain`) VALUES
(1,  1, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '上午', 10, 9),
(2,  1, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '下午', 10, 10),
(3,  1, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '上午', 10, 10),
(4,  2, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '上午', 10, 10),
(5,  2, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '下午', 10, 10),
(6,  3, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '上午', 10, 10),
(7,  3, DATE_ADD(CURDATE(), INTERVAL 3 DAY), '下午', 10, 10),
(8,  4, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '下午', 10, 10),
(9,  4, DATE_ADD(CURDATE(), INTERVAL 3 DAY), '上午', 10, 10),
(10, 5, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '上午', 10, 10),
(11, 5, DATE_ADD(CURDATE(), INTERVAL 3 DAY), '下午', 10, 10);

-- 样例挂号：patient01 挂了张伟医生明天上午的号（待就诊）
INSERT INTO `appointment` (`id`, `patient_id`, `doctor_id`, `schedule_id`, `appoint_time`, `status`) VALUES
(1, 1007, 1, 1, TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 1 DAY), '09:00:00'), 0);

-- 公告
INSERT INTO `notice` (`id`, `title`, `content`, `create_time`) VALUES
(1, '冬季呼吸道疾病预防指南', '近期气温下降，呼吸道疾病进入高发期。请市民注意保暖、勤洗手、多通风，前往人群密集场所建议佩戴口罩；如出现发热、持续咳嗽等症状请及时就医。', NOW() - INTERVAL 2 DAY),
(2, '门诊预约挂号须知', '本院实行分时段预约就诊。请通过挂号系统提前预约，就诊当日携带身份证或医保卡，按预约时段提前 15 分钟到相应科室候诊；如需退号，请在就诊时间前操作。', NOW() - INTERVAL 1 DAY),
(3, '元旦假期门诊安排', '元旦当天上午各科室正常开诊，下午停诊；急诊 24 小时开放。请合理安排就诊时间，给您带来不便敬请谅解。', NOW());