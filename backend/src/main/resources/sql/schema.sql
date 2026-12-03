-- =============================================================
-- 任务协作管理系统 - 数据库结构 (MySQL 8 / utf8mb4)
-- 说明：本脚本由 Spring (spring.sql.init.mode=always) 在启动时自动执行，
--       使用 IF NOT EXISTS 保证幂等；种子数据见 DataInitializer.java。
-- 设计取舍：角色采用 sys_user.role 枚举字段（USER/ADMIN），未拆分为独立角色表，
--          以匹配「两种固定角色」的业务范围，降低理解成本（详见 README 假设说明）。
-- =============================================================

-- ------------------------- 用户表 -------------------------
CREATE TABLE IF NOT EXISTS `sys_user`
(
    `id`            bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `username`      varchar(50)  NOT NULL COMMENT '登录用户名',
    `password`      varchar(100) NOT NULL COMMENT '密码(BCrypt加密，禁止明文)',
    `nickname`      varchar(50)           DEFAULT NULL COMMENT '昵称/显示名',
    `email`         varchar(100)          DEFAULT NULL COMMENT '邮箱',
    `role`          varchar(20)  NOT NULL DEFAULT 'USER' COMMENT '角色：USER-普通用户 ADMIN-管理员',
    `status`        tinyint      NOT NULL DEFAULT 1 COMMENT '账号状态：0-禁用 1-正常',
    `create_time`   datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`       tinyint      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删 1-已删',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT ='系统用户表';

-- ------------------------- 任务表 -------------------------
CREATE TABLE IF NOT EXISTS `biz_task`
(
    `id`           bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id`      bigint unsigned NOT NULL COMMENT '任务所属用户ID（数据隔离依据）',
    `title`        varchar(100) NOT NULL COMMENT '任务标题',
    `description`  text COMMENT '任务描述',
    `due_date`     date                  DEFAULT NULL COMMENT '截止日期',
    `priority`     tinyint      NOT NULL DEFAULT 2 COMMENT '优先级：1-高 2-中 3-低',
    `status`       tinyint      NOT NULL DEFAULT 0 COMMENT '状态：0-待处理 1-进行中 2-已完成',
    `create_time`  datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`  datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`      tinyint      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删 1-已删',
    PRIMARY KEY (`id`),
    -- 高频查询：某人按状态/优先级筛选 + 标题搜索 + 创建时间排序
    KEY `idx_user_status` (`user_id`, `status`),
    KEY `idx_user_priority` (`user_id`, `priority`),
    KEY `idx_user_create_time` (`user_id`, `create_time`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT ='任务表';
