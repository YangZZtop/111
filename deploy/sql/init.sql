-- ============================================================
-- 图书管理系统 数据库初始化脚本
-- 为每个微服务创建独立数据库（库表分离），并写入演示数据。
-- Seata AT 模式要求每个参与库都包含 undo_log 表。
-- ============================================================

SET NAMES utf8mb4;

-- ---------------------------------------------------------
-- 1. 用户库
-- ---------------------------------------------------------
CREATE DATABASE IF NOT EXISTS `library_user` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `library_user`;

CREATE TABLE IF NOT EXISTS `tb_user` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username`    VARCHAR(64)  NOT NULL COMMENT '用户名',
  `password`    VARCHAR(128) NOT NULL COMMENT '密码(MD5加盐)',
  `role`        VARCHAR(16)  NOT NULL DEFAULT 'READER' COMMENT '角色 READER/ADMIN',
  `real_name`   VARCHAR(64)  DEFAULT NULL COMMENT '真实姓名',
  `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
  `email`       VARCHAR(64)  DEFAULT NULL COMMENT '邮箱',
  `create_time` DATETIME     DEFAULT NULL COMMENT '创建时间',
  `update_time` DATETIME     DEFAULT NULL COMMENT '更新时间',
  `deleted`     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 演示账号：密码均为 123456（MD5(123456 + library-cloud@2024)）
INSERT INTO `tb_user` (`username`,`password`,`role`,`real_name`,`phone`,`email`,`create_time`,`update_time`)
VALUES
('admin','c20ad4d76fe97759aa27a0c99bff6710','ADMIN','管理员','13800000000','admin@library.com',NOW(),NOW()),
('reader','c20ad4d76fe97759aa27a0c99bff6710','READER','张三','13900000000','reader@library.com',NOW(),NOW())
ON DUPLICATE KEY UPDATE `update_time`=NOW();

-- ---------------------------------------------------------
-- 2. 图书库（Seata 参与者）
-- ---------------------------------------------------------
CREATE DATABASE IF NOT EXISTS `library_book` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `library_book`;

CREATE TABLE IF NOT EXISTS `tb_book` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `isbn`        VARCHAR(32)  NOT NULL COMMENT 'ISBN',
  `title`       VARCHAR(128) NOT NULL COMMENT '书名',
  `author`      VARCHAR(64)  DEFAULT NULL COMMENT '作者',
  `publisher`   VARCHAR(64)  DEFAULT NULL COMMENT '出版社',
  `category`    VARCHAR(32)  DEFAULT NULL COMMENT '分类',
  `price`       DECIMAL(10,2) DEFAULT NULL COMMENT '定价',
  `stock`       INT          NOT NULL DEFAULT 0 COMMENT '可借库存',
  `cover_url`   VARCHAR(255) DEFAULT NULL COMMENT '封面地址',
  `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '0下架1在架',
  `create_time` DATETIME     DEFAULT NULL,
  `update_time` DATETIME     DEFAULT NULL,
  `deleted`     TINYINT      NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_title` (`title`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图书表';

INSERT INTO `tb_book` (`isbn`,`title`,`author`,`publisher`,`category`,`price`,`stock`,`status`,`create_time`,`update_time`)
VALUES
('9787111128069','Java核心技术·卷I','Cay S. Horstmann','机械工业出版社','计算机',119.00,5,1,NOW(),NOW()),
('9787115547989','深入理解计算机系统','Randal E. Bryant','人民邮电出版社','计算机',139.00,3,1,NOW(),NOW()),
('9787121362217','Spring Cloud Alibaba微服务','方志朋','电子工业出版社','计算机',99.00,2,1,NOW(),NOW()),
('9787020024759','红楼梦','曹雪芹','人民文学出版社','文学',59.70,1,1,NOW(),NOW())
ON DUPLICATE KEY UPDATE `update_time`=NOW();

-- Seata undo_log
CREATE TABLE IF NOT EXISTS `undo_log` (
  `branch_id`     BIGINT       NOT NULL COMMENT 'branch transaction id',
  `xid`           VARCHAR(128) NOT NULL COMMENT 'global transaction id',
  `context`       VARCHAR(128) NOT NULL COMMENT 'undo_log context',
  `rollback_info` LONGBLOB     NOT NULL COMMENT 'rollback info',
  `log_status`    INT          NOT NULL COMMENT '0:normal,1:defense',
  `log_created`   DATETIME(6)  NOT NULL,
  `log_modified`  DATETIME(6)  NOT NULL,
  UNIQUE KEY `ux_undo_log` (`xid`,`branch_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AT mode undo table';

-- ---------------------------------------------------------
-- 3. 借阅库（Seata 发起方）
-- ---------------------------------------------------------
CREATE DATABASE IF NOT EXISTS `library_borrow` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `library_borrow`;

CREATE TABLE IF NOT EXISTS `tb_borrow` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`     BIGINT       NOT NULL COMMENT '借阅人ID',
  `book_id`     BIGINT       NOT NULL COMMENT '图书ID',
  `book_title`  VARCHAR(128) DEFAULT NULL COMMENT '图书标题快照',
  `status`      VARCHAR(16)  NOT NULL DEFAULT 'BORROWED' COMMENT 'BORROWED/RETURNED',
  `borrow_time` DATETIME     DEFAULT NULL COMMENT '借出时间',
  `due_time`    DATETIME     DEFAULT NULL COMMENT '应还时间',
  `return_time` DATETIME     DEFAULT NULL COMMENT '归还时间',
  `create_time` DATETIME     DEFAULT NULL,
  `update_time` DATETIME     DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_book` (`book_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='借阅记录表';

CREATE TABLE IF NOT EXISTS `undo_log` (
  `branch_id`     BIGINT       NOT NULL COMMENT 'branch transaction id',
  `xid`           VARCHAR(128) NOT NULL COMMENT 'global transaction id',
  `context`       VARCHAR(128) NOT NULL COMMENT 'undo_log context',
  `rollback_info` LONGBLOB     NOT NULL COMMENT 'rollback info',
  `log_status`    INT          NOT NULL COMMENT '0:normal,1:defense',
  `log_created`   DATETIME(6)  NOT NULL,
  `log_modified`  DATETIME(6)  NOT NULL,
  UNIQUE KEY `ux_undo_log` (`xid`,`branch_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AT mode undo table';
