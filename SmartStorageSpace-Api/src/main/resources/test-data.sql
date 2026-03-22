-- 测试数据脚本
USE smart_storage;

-- 插入更多测试用户
INSERT INTO `user` (username, password, real_name, student_id, phone, email, role, status) VALUES 
('zhangsan', '$2a$10$0/ROqmvcKgoB/khu5D434.08Y2M.o9o/XPOXFZVcPtZd1g5gkRHZi', '张三', '2021001001', '13800001001', 'zhangsan@stu.edu.cn', 0, 1),
('lisi', '$2a$10$0/ROqmvcKgoB/khu5D434.08Y2M.o9o/XPOXFZVcPtZd1g5gkRHZi', '李四', '2021001002', '13800001002', 'lisi@stu.edu.cn', 0, 1),
('wangwu', '$2a$10$0/ROqmvcKgoB/khu5D434.08Y2M.o9o/XPOXFZVcPtZd1g5gkRHZi', '王五', '2021001003', '13800001003', 'wangwu@stu.edu.cn', 0, 1),
('zhaoliu', '$2a$10$0/ROqmvcKgoB/khu5D434.08Y2M.o9o/XPOXFZVcPtZd1g5gkRHZi', '赵六', '2021001004', '13800001004', 'zhaoliu@stu.edu.cn', 0, 1),
('sunqi', '$2a$10$0/ROqmvcKgoB/khu5D434.08Y2M.o9o/XPOXFZVcPtZd1g5gkRHZi', '孙七', '2021001005', '13800001005', 'sunqi@stu.edu.cn', 0, 1),
('zhouba', '$2a$10$0/ROqmvcKgoB/khu5D434.08Y2M.o9o/XPOXFZVcPtZd1g5gkRHZi', '周八', '2021001006', '13800001006', 'zhouba@stu.edu.cn', 0, 1),
('wujiu', '$2a$10$0/ROqmvcKgoB/khu5D434.08Y2M.o9o/XPOXFZVcPtZd1g5gkRHZi', '吴九', '2022001001', '13800001007', 'wujiu@stu.edu.cn', 0, 1),
('zhengshi', '$2a$10$0/ROqmvcKgoB/khu5D434.08Y2M.o9o/XPOXFZVcPtZd1g5gkRHZi', '郑十', '2022001002', '13800001008', 'zhengshi@stu.edu.cn', 0, 1),
('teacher1', '$2a$10$0/ROqmvcKgoB/khu5D434.08Y2M.o9o/XPOXFZVcPtZd1g5gkRHZi', '刘老师', 'T001', '13800002001', 'teacher1@edu.cn', 0, 1),
('teacher2', '$2a$10$0/ROqmvcKgoB/khu5D434.08Y2M.o9o/XPOXFZVcPtZd1g5gkRHZi', '陈老师', 'T002', '13800002002', 'teacher2@edu.cn', 0, 1);

-- 禁用一些测试用户
UPDATE `user` SET status = 0 WHERE username = 'testuser';

-- 更新格子状态：模拟一些格子被租用
UPDATE `storage_grid` SET status = 1, current_user_id = 4, start_time = '2026-02-01 10:00:00', end_time = '2026-03-01 10:00:00' WHERE grid_no = 'A-01';
UPDATE `storage_grid` SET status = 1, current_user_id = 5, start_time = '2026-02-05 14:30:00', end_time = '2026-03-05 14:30:00' WHERE grid_no = 'A-02';
UPDATE `storage_grid` SET status = 1, current_user_id = 6, start_time = '2026-02-10 09:00:00', end_time = '2026-03-10 09:00:00' WHERE grid_no = 'B-01';

-- 设置一些格子为维护状态
UPDATE `storage_grid` SET status = 2 WHERE grid_no = 'C-05';

-- 插入订单数据（待支付、已支付、使用中、已完成、已退订）
INSERT INTO `orders` (order_no, user_id, grid_id, size, duration, total_amount, payment_status, order_status, start_time, end_time, create_time, update_time) VALUES 
('ORD20260201100001', 4, 1, '大', 30, 60.00, 1, '使用中', '2026-02-01 10:00:00', '2026-03-01 10:00:00', '2026-02-01 09:55:00', '2026-02-01 10:00:00'),
('ORD20260205100002', 5, 2, '大', 30, 60.00, 1, '使用中', '2026-02-05 14:30:00', '2026-03-05 14:30:00', '2026-02-05 14:25:00', '2026-02-05 14:30:00'),
('ORD20260210100003', 6, 5, '中', 30, 45.00, 1, '使用中', '2026-02-10 09:00:00', '2026-03-10 09:00:00', '2026-02-10 08:55:00', '2026-02-10 09:00:00'),
('ORD20260215100004', 7, 9, '小', 30, 30.00, 1, '已完成', '2026-01-15 10:00:00', '2026-02-14 10:00:00', '2026-01-15 09:50:00', '2026-02-14 10:00:00'),
('ORD20260220100005', 8, 10, '小', 15, 15.00, 1, '已完成', '2026-01-20 15:00:00', '2026-02-04 15:00:00', '2026-01-20 14:50:00', '2026-02-04 15:00:00'),
('ORD20260225100006', 9, 11, '小', 7, 7.00, 1, '已退订', '2026-01-25 11:00:00', '2026-02-01 11:00:00', '2026-01-25 10:50:00', '2026-01-28 16:00:00'),
('ORD20260227100007', 4, 3, '大', 30, 60.00, 0, '待支付', NULL, NULL, '2026-02-27 15:00:00', '2026-02-27 15:00:00'),
('ORD20260227100008', 5, 6, '中', 20, 30.00, 0, '待支付', NULL, NULL, '2026-02-27 16:00:00', '2026-02-27 16:00:00'),
('ORD20260227100009', 7, 13, '小', 60, 60.00, 0, '待支付', NULL, NULL, '2026-02-27 17:00:00', '2026-02-27 17:00:00');

-- 更新已退订订单的退款信息
UPDATE `orders` SET refund_amount = 5.00, refund_time = '2026-01-28 16:00:00' WHERE order_no = 'ORD20260225100006';

-- 插入支付记录
INSERT INTO `payment_record` (user_id, order_id, payment_no, payment_method, payment_amount, payment_status, payment_time, refund_no, refund_amount, refund_time) VALUES 
(4, 1, 'PAY20260201100001', '微信', 60.00, 1, '2026-02-01 10:00:01', NULL, NULL, NULL),
(5, 2, 'PAY20260205100002', '支付宝', 60.00, 1, '2026-02-05 14:30:05', NULL, NULL, NULL),
(6, 3, 'PAY20260210100003', '微信', 45.00, 1, '2026-02-10 09:00:03', NULL, NULL, NULL),
(7, 4, 'PAY20260215100004', '支付宝', 30.00, 1, '2026-01-15 09:50:02', 'REF20260214100001', 0.00, '2026-02-14 10:00:00'),
(8, 5, 'PAY20260220100005', '微信', 15.00, 1, '2026-01-20 14:50:03', NULL, NULL, NULL),
(9, 6, 'PAY20260225100006', '支付宝', 7.00, 1, '2026-01-25 10:50:04', 'REF20260128000001', 5.00, '2026-01-28 16:00:00');

-- 插入消息记录
INSERT INTO `message` (user_id, message_type, title, content, read_status, send_time) VALUES 
(4, '到期提醒', '格子租用即将到期', '您租用的A-01格子将于2026年3月1日到期，请及时续订或处理。', 0, '2026-02-25 10:00:00'),
(4, '系统通知', '欢迎使用智存空间', '恭喜您成为智存空间的用户，祝您使用愉快！', 1, '2026-02-01 10:05:00'),
(5, '系统通知', '欢迎使用智存空间', '恭喜您成为智存空间的用户，祝您使用愉快！', 1, '2026-02-05 14:35:00'),
(6, '系统通知', '欢迎使用智存空间', '恭喜您成为智存空间的用户，祝您使用愉快！', 1, '2026-02-10 09:05:00'),
(7, '退款成功', '退款已到账', '您的退款5.00元已原路退回，请注意查收。', 1, '2026-01-28 16:00:00'),
(7, '系统通知', '欢迎使用智存空间', '恭喜您成为智存空间的用户，祝您使用愉快！', 1, '2026-01-15 09:55:00'),
(8, '系统通知', '欢迎使用智存空间', '恭喜您成为智存空间的用户，祝您使用愉快！', 1, '2026-01-20 14:55:00'),
(4, '逾期提示', '格子租用已逾期', '您租用的A-01格子已逾期，请尽快处理！', 0, '2026-02-27 08:00:00'),
(1, '系统通知', '新用户注册', '有新的用户注册：zhangsan', 1, '2026-02-27 10:00:00'),
(1, '系统通知', '新订单创建', '用户newuser创建了新订单：ORD20260227100007', 1, '2026-02-27 15:00:00');

-- 插入操作日志
INSERT INTO `operation_log` (user_id, operation_type, operation_content, ip_address, user_agent, operation_time) VALUES 
(4, '用户登录', '用户登录系统', '127.0.0.1', 'Mozilla/5.0', '2026-02-01 09:55:00'),
(4, '创建订单', '创建订单ORD20260201100001', '127.0.0.1', 'Mozilla/5.0', '2026-02-01 09:55:00'),
(4, '支付', '支付60.00元', '127.0.0.1', 'Mozilla/5.0', '2026-02-01 10:00:00'),
(5, '用户登录', '用户登录系统', '127.0.0.1', 'Mozilla/5.0', '2026-02-05 14:25:00'),
(6, '用户登录', '用户登录系统', '127.0.0.1', 'Mozilla/5.0', '2026-02-10 08:55:00'),
(7, '用户登录', '用户登录系统', '127.0.0.1', 'Mozilla/5.0', '2026-01-15 09:50:00'),
(7, '退订', '申请退订订单ORD20260225100006', '127.0.0.1', 'Mozilla/5.0', '2026-01-28 15:50:00'),
(1, '系统管理', '查看系统统计', '127.0.0.1', 'Mozilla/5.0', '2026-02-27 10:00:00');

-- 验证数据
SELECT '用户数据:' AS '';
SELECT COUNT(*) AS total_users FROM `user`;
SELECT username, real_name, role, status FROM `user`;

SELECT '格子数据:' AS '';
SELECT COUNT(*) AS total_grids FROM `storage_grid`;
SELECT grid_no, size, status, current_user_id FROM `storage_grid`;

SELECT '订单数据:' AS '';
SELECT COUNT(*) AS total_orders FROM `orders`;
SELECT order_no, user_id, size, payment_status, order_status FROM `orders`;

SELECT '支付记录:' AS '';
SELECT COUNT(*) AS total_payments FROM `payment_record`;

SELECT '消息记录:' AS '';
SELECT COUNT(*) AS total_messages FROM `message`;
