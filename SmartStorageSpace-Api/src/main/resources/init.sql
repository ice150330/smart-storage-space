-- 创建数据库
CREATE DATABASE IF NOT EXISTS smart_storage CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE smart_storage;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(255) NOT NULL COMMENT '密码(Bcrypt加密)',
  `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
  `student_id` VARCHAR(50) DEFAULT NULL COMMENT '学号/工号',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `role` TINYINT NOT NULL DEFAULT '0' COMMENT '角色: 0-用户, 1-管理员',
  `status` TINYINT NOT NULL DEFAULT '1' COMMENT '状态: 0-禁用, 1-正常',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 格子表
CREATE TABLE IF NOT EXISTS `storage_grid` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `grid_no` VARCHAR(50) NOT NULL COMMENT '格子编号',
  `size` VARCHAR(10) NOT NULL COMMENT '规格: 大/中/小',
  `location` VARCHAR(100) DEFAULT NULL COMMENT '位置信息',
  `status` TINYINT NOT NULL DEFAULT '0' COMMENT '状态: 0-空闲, 1-占用, 2-维护',
  `rent_price` DECIMAL(10,2) NOT NULL COMMENT '租金(元/天)',
  `current_user_id` BIGINT DEFAULT NULL COMMENT '当前占用用户ID',
  `start_time` DATETIME DEFAULT NULL COMMENT '租用开始时间',
  `end_time` DATETIME DEFAULT NULL COMMENT '租用结束时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_grid_no` (`grid_no`),
  KEY `idx_status` (`status`),
  KEY `idx_user_id` (`current_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='格子表';

-- 订单表
CREATE TABLE IF NOT EXISTS `orders` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_no` VARCHAR(64) NOT NULL COMMENT '订单号',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `grid_id` BIGINT NOT NULL COMMENT '格子ID',
  `size` VARCHAR(10) NOT NULL COMMENT '规格',
  `duration` INT NOT NULL COMMENT '租用时长(天)',
  `total_amount` DECIMAL(10,2) NOT NULL COMMENT '总金额',
  `payment_status` TINYINT NOT NULL DEFAULT '0' COMMENT '支付状态: 0-未付, 1-已付',
  `order_status` VARCHAR(20) NOT NULL DEFAULT '待支付' COMMENT '订单状态',
  `start_time` DATETIME DEFAULT NULL COMMENT '服务开始时间',
  `end_time` DATETIME DEFAULT NULL COMMENT '服务结束时间',
  `refund_amount` DECIMAL(10,2) DEFAULT NULL COMMENT '退款金额',
  `refund_time` DATETIME DEFAULT NULL COMMENT '退款时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_grid_id` (`grid_id`),
  KEY `idx_order_status` (`order_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 支付记录表
CREATE TABLE IF NOT EXISTS `payment_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `payment_no` VARCHAR(64) NOT NULL COMMENT '支付流水号',
  `payment_method` VARCHAR(20) NOT NULL COMMENT '支付方式: 微信/支付宝',
  `payment_amount` DECIMAL(10,2) NOT NULL COMMENT '支付金额',
  `payment_status` TINYINT NOT NULL DEFAULT '0' COMMENT '支付状态',
  `payment_time` DATETIME DEFAULT NULL COMMENT '支付时间',
  `refund_no` VARCHAR(64) DEFAULT NULL COMMENT '退款流水号',
  `refund_amount` DECIMAL(10,2) DEFAULT NULL COMMENT '退款金额',
  `refund_time` DATETIME DEFAULT NULL COMMENT '退款时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_payment_no` (`payment_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付记录表';

-- 消息记录表
CREATE TABLE IF NOT EXISTS `message` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `message_type` VARCHAR(50) NOT NULL COMMENT '消息类型',
  `title` VARCHAR(100) NOT NULL COMMENT '标题',
  `content` TEXT NOT NULL COMMENT '内容',
  `read_status` TINYINT NOT NULL DEFAULT '0' COMMENT '已读状态: 0-未读, 1-已读',
  `send_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_read_status` (`read_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息记录表';

-- 操作日志表
CREATE TABLE IF NOT EXISTS `operation_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT DEFAULT NULL COMMENT '操作用户ID',
  `operation_type` VARCHAR(50) NOT NULL COMMENT '操作类型',
  `operation_content` VARCHAR(500) DEFAULT NULL COMMENT '操作内容',
  `ip_address` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
  `user_agent` VARCHAR(500) DEFAULT NULL COMMENT '浏览器UA',
  `operation_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_operation_time` (`operation_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 初始化管理员用户 (密码: admin123)
INSERT INTO `user` (username, password, real_name, student_id, phone, email, role, status) 
VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '管理员', 'admin001', '13800138000', 'admin@smartstorage.cn', 1, 1);

-- 初始化测试用户 (密码: user123)
INSERT INTO `user` (username, password, real_name, student_id, phone, email, role, status) 
VALUES ('testuser', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '测试用户', '2021001001', '13900139000', 'test@smartstorage.cn', 0, 1);

-- 初始化格子数据
INSERT INTO `storage_grid` (grid_no, size, location, status, rent_price) VALUES 
('A-01', '大', '1号楼1层', 0, 2.00),
('A-02', '大', '1号楼1层', 0, 2.00),
('A-03', '大', '1号楼1层', 0, 2.00),
('A-04', '大', '1号楼1层', 0, 2.00),
('B-01', '中', '1号楼2层', 0, 1.50),
('B-02', '中', '1号楼2层', 0, 1.50),
('B-03', '中', '1号楼2层', 0, 1.50),
('B-04', '中', '1号楼2层', 0, 1.50),
('C-01', '小', '2号楼1层', 0, 1.00),
('C-02', '小', '2号楼1层', 0, 1.00),
('C-03', '小', '2号楼1层', 0, 1.00),
('C-04', '小', '2号楼1层', 0, 1.00),
('C-05', '小', '2号楼1层', 0, 1.00),
('C-06', '小', '2号楼1层', 0, 1.00),
('D-01', '小', '2号楼2层', 0, 1.00),
('D-02', '小', '2号楼2层', 0, 1.00);
