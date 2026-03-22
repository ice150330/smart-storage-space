# 智存空间系统 - 后端开发指南

## 一、项目概述

### 1.1 系统定位

智存空间系统后端采用Spring Boot框架构建，提供完整的RESTful API服务，支持用户认证、格子管理、订单处理、支付集成、消息推送等功能。系统设计遵循高内聚、低耦合的原则，采用分层架构确保代码可维护性和可扩展性。

### 1.2 技术选型

| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 17 | LTS版本，性能优秀 |
| Spring Boot | 3.x | 简化Spring开发 |
| Spring Security | 6.x | 安全认证与授权 |
| MyBatis Plus | 3.5.x | 持久层框架 |
| MySQL | 8.0 | 主数据库 |
| Redis | 7.x | 缓存与会话存储 |
| JWT | 0.11.x | 令牌认证 |
| Maven | 3.8+ | 项目构建 |

### 1.3 架构特点

- **分层架构**：Controller → Service → Mapper → Entity
- **RESTful设计**：统一资源定位，标准HTTP方法
- **JWT认证**：无状态令牌，支持分布式部署
- **Redis缓存**：热点数据缓存，提升性能
- **统一响应**：标准响应格式封装

---

## 二、项目结构

### 2.1 目录组织

```
SmartStorageSpace-Api/
├── src/main/java/com/smartstorage/
│   ├── SmartStorageApplication.java    # 启动类
│   ├── config/                         # 配置类
│   │   ├── CorsConfig.java            # 跨域配置
│   │   ├── RedisConfig.java           # Redis配置
│   │   ├── SecurityConfig.java        # 安全配置
│   │   └── MyBatisPlusConfig.java     # MyBatis Plus配置
│   ├── controller/                     # 控制器层
│   │   ├── AuthController.java        # 认证控制器
│   │   ├── UserController.java        # 用户控制器
│   │   ├── StorageGridController.java # 格子控制器
│   │   ├── OrderController.java       # 订单控制器
│   │   ├── PaymentController.java     # 支付控制器
│   │   ├── MessageController.java      # 消息控制器
│   │   └── admin/                      # 管理员控制器
│   │       ├── AdminUserController.java
│   │       ├── AdminOrderController.java
│   │       ├── AdminGridController.java
│   │       ├── AdminSystemController.java
│   │       └── AdminMessageController.java
│   ├── service/                        # 业务逻辑层
│   │   ├── impl/                       # 实现类
│   │   ├── AuthService.java
│   │   ├── UserService.java
│   │   ├── StorageGridService.java
│   │   ├── OrderService.java
│   │   ├── PaymentService.java
│   │   └── MessageService.java
│   ├── mapper/                         # 数据访问层
│   │   ├── UserMapper.java
│   │   ├── StorageGridMapper.java
│   │   ├── OrderMapper.java
│   │   ├── PaymentRecordMapper.java
│   │   ├── MessageMapper.java
│   │   └── OperationLogMapper.java
│   ├── entity/                         # 实体类
│   │   ├── User.java
│   │   ├── StorageGrid.java
│   │   ├── Order.java
│   │   ├── PaymentRecord.java
│   │   ├── Message.java
│   │   └── OperationLog.java
│   ├── dto/                           # 数据传输对象
│   │   ├── LoginDTO.java
│   │   ├── RegisterDTO.java
│   │   ├── OrderDTO.java
│   │   └── SystemStatsDTO.java
│   ├── vo/                            # 视图对象
│   │   ├── Result.java                # 统一响应
│   │   ├── LoginVO.java
│   │   └── OrderVO.java
│   ├── common/                        # 公共组件
│   │   ├── constants/                  # 常量定义
│   │   │   ├── AppConstants.java
│   │   │   └── OrderConstants.java
│   │   ├── exception/                  # 异常处理
│   │   │   ├── BusinessException.java
│   │   │   └── GlobalExceptionHandler.java
│   │   └── utils/                      # 工具类
│   │       ├── JwtUtils.java
│   │       ├── EncryptUtils.java
│   │       └── IdGenerator.java
│   └── security/                      # 安全组件
│       ├── JwtAuthenticationFilter.java
│       ├── JwtAuthenticationEntryPoint.java
│       └── CustomUserDetailsService.java
├── src/main/resources/
│   ├── application.yml                # 主配置文件
│   ├── application-dev.yml           # 开发环境配置
│   ├── application-prod.yml          # 生产环境配置
│   ├── mapper/                       # MyBatis映射文件
│   │   ├── UserMapper.xml
│   │   ├── StorageGridMapper.xml
│   │   └── OrderMapper.xml
│   └── static/                       # 静态资源
├── src/test/java/                     # 测试类
├── pom.xml                            # Maven配置
└── README.md
```

### 2.2 包结构说明

| 包名 | 说明 | 职责 |
|------|------|------|
| controller | 控制器层 | 接收请求，参数校验，调用Service |
| service | 业务逻辑层 | 核心业务逻辑处理 |
| mapper | 数据访问层 | 数据库操作 |
| entity | 实体类 | 数据库表映射对象 |
| dto | 数据传输对象 | 请求参数封装 |
| vo | 视图对象 | 响应数据封装 |
| common | 公共组件 | 常量、异常、工具类 |
| security | 安全组件 | 认证、授权、JWT处理 |
| config | 配置类 | 框架配置 |

---

## 三、数据库设计

### 3.1 数据库概览

| 表名 | 说明 | 主键 |
|------|------|------|
| user | 用户表 | id |
| storage_grid | 格子表 | id |
| order | 订单表 | id |
| payment_record | 支付记录表 | id |
| message | 消息记录表 | id |
| operation_log | 操作日志表 | id |

### 3.2 用户表 (user)

存储系统用户信息，包括普通用户和管理员。

```sql
CREATE TABLE `user` (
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
```

**字段说明**：

| 字段 | 类型 | 说明 | 备注 |
|------|------|------|------|
| id | BIGINT | 主键 | 自增 |
| username | VARCHAR | 用户名 | 唯一索引 |
| password | VARCHAR | 密码 | BCrypt加密 |
| real_name | VARCHAR | 真实姓名 | 可选 |
| student_id | VARCHAR | 学号/工号 | 可选 |
| phone | VARCHAR | 手机号 | 唯一索引 |
| email | VARCHAR | 邮箱 | 可选 |
| role | TINYINT | 角色 | 0:用户, 1:管理员 |
| status | TINYINT | 状态 | 0:禁用, 1:正常 |
| create_time | DATETIME | 创建时间 | 自动 |
| update_time | DATETIME | 更新时间 | 自动 |

### 3.3 格子表 (storage_grid)

存储格子基本信息、状态和租用信息。

```sql
CREATE TABLE `storage_grid` (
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
```

**字段说明**：

| 字段 | 类型 | 说明 | 备注 |
|------|------|------|------|
| id | BIGINT | 主键 | 自增 |
| grid_no | VARCHAR | 格子编号 | 唯一索引，如 A-01、B-02 |
| size | VARCHAR | 规格 | 大/中/小 |
| location | VARCHAR | 位置 | 如 1号楼1层 |
| status | TINYINT | 状态 | 0:空闲, 1:占用, 2:维护 |
| rent_price | DECIMAL | 日租金 | 元/天 |
| current_user_id | BIGINT | 当前用户 | 占用时有效 |
| start_time | DATETIME | 开始时间 | 租用开始 |
| end_time | DATETIME | 结束时间 | 租用结束 |
| create_time | DATETIME | 创建时间 | 自动 |

### 3.4 订单表 (order)

存储用户租用格子的订单信息。

```sql
CREATE TABLE `orders` (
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
```

**字段说明**：

| 字段 | 类型 | 说明 | 备注 |
|------|------|------|------|
| id | BIGINT | 主键 | 自增 |
| order_no | VARCHAR | 订单号 | 唯一索引 |
| user_id | BIGINT | 用户ID | 索引 |
| grid_id | BIGINT | 格子ID | 索引 |
| size | VARCHAR | 规格 | 大/中/小 |
| duration | INT | 时长(天) | 租用天数 |
| total_amount | DECIMAL | 总金额 | 元 |
| payment_status | TINYINT | 支付状态 | 0:未付, 1:已付 |
| order_status | VARCHAR | 订单状态 | 待支付/已支付/使用中/已完成/已退订 |
| start_time | DATETIME | 开始时间 | 服务开始 |
| end_time | DATETIME | 结束时间 | 服务结束 |
| refund_amount | DECIMAL | 退款金额 | 退订时 |
| refund_time | DATETIME | 退款时间 | 退订时间 |
| create_time | DATETIME | 创建时间 | 自动 |
| update_time | DATETIME | 更新时间 | 自动 |

### 3.5 支付记录表 (payment_record)

存储支付和退款的详细信息。

```sql
CREATE TABLE `payment_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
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
  KEY `idx_order_id` (`order_id`),
  KEY `idx_payment_no` (`payment_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付记录表';
```

### 3.6 消息记录表 (message)

存储系统推送的消息记录。

```sql
CREATE TABLE `message` (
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
```

**消息类型**：
- 到期提醒：租用即将到期
- 逾期提示：已逾期未处理
- 退款成功：退款到账通知
- 系统通知：系统公告

### 3.7 操作日志表 (operation_log)

记录用户和管理员的重要操作。

```sql
CREATE TABLE `operation_log` (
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
```

---

## 四、API接口设计

### 4.1 接口规范

#### 4.1.1 基础信息

| 项目 | 说明 |
|------|------|
| 基础URL | `/api/v1` |
| 认证方式 | Bearer Token (JWT) |
| 请求格式 | JSON |
| 响应编码 | UTF-8 |

#### 4.1.2 统一响应格式

```json
// 成功响应
{
  "code": 200,
  "message": "success",
  "data": {}
}

// 失败响应
{
  "code": 400,
  "message": "错误信息",
  "data": null
}
```

#### 4.1.3 错误码定义

| 错误码 | 说明 |
|--------|------|
| 200 | 成功 |
| 400 | 请求参数错误 |
| 401 | 未授权/Token过期 |
| 403 | 禁止访问 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

### 4.2 认证接口

#### 4.2.1 用户登录

```
POST /api/v1/auth/login
```

**请求参数**：

```json
{
  "username": "user001",
  "password": "password123"
}
```

**响应示例**：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "user": {
      "id": 1,
      "username": "user001",
      "realName": "张三",
      "studentId": "2021001001",
      "phone": "13800138000",
      "email": "zhangsan@example.com",
      "role": 0,
      "status": 1
    }
  }
}
```

#### 4.2.2 用户注册

```
POST /api/v1/auth/register
```

**请求参数**：

```json
{
  "username": "user001",
  "password": "password123",
  "realName": "张三",
  "studentId": "2021001001",
  "phone": "13800138000",
  "email": "zhangsan@example.com",
  "verifyCode": "123456"
}
```

#### 4.2.3 获取用户信息

```
GET /api/v1/auth/info
```

**请求头**：

```
Authorization: Bearer {token}
```

**响应示例**：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "username": "user001",
    "realName": "张三",
    "studentId": "2021001001",
    "phone": "13800138000",
    "email": "zhangsan@example.com",
    "role": 0,
    "status": 1,
    "createTime": "2026-01-01 10:00:00"
  }
}
```

#### 4.2.4 发送验证码

```
POST /api/v1/auth/send-code
```

**请求参数**：

```json
{
  "phone": "13800138000"
}
```

#### 4.2.5 重置密码

```
POST /api/v1/auth/reset-password
```

**请求参数**：

```json
{
  "phone": "13800138000",
  "verifyCode": "123456",
  "password": "newpassword123"
}
```

### 4.3 用户管理接口

#### 4.3.1 获取用户列表

```
GET /api/v1/users
```

**查询参数**：

| 参数 | 类型 | 说明 |
|------|------|------|
| page | int | 页码，默认1 |
| pageSize | int | 每页数量，默认10 |
| keyword | string | 关键词搜索 |
| role | int | 角色筛选 |
| status | int | 状态筛选 |

**响应示例**：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "list": [
      {
        "id": 1,
        "username": "user001",
        "realName": "张三",
        "studentId": "2021001001",
        "phone": "13800138000",
        "role": 0,
        "status": 1,
        "createTime": "2026-01-01 10:00:00"
      }
    ],
    "total": 100
  }
}
```

#### 4.3.2 获取用户详情

```
GET /api/v1/users/{userId}
```

#### 4.3.3 更新用户信息

```
PUT /api/v1/users/{userId}
```

**请求参数**：

```json
{
  "realName": "张三",
  "phone": "13800138000",
  "email": "zhangsan@example.com"
}
```

#### 4.3.4 修改密码

```
PUT /api/v1/users/password
```

**请求参数**：

```json
{
  "oldPassword": "oldpassword123",
  "newPassword": "newpassword123"
}
```

### 4.4 格子管理接口

#### 4.4.1 获取格子列表

```
GET /api/v1/storage-grids
```

**查询参数**：

| 参数 | 类型 | 说明 |
|------|------|------|
| page | int | 页码 |
| pageSize | int | 每页数量 |
| size | string | 规格筛选 |
| status | int | 状态筛选 |
| location | string | 位置筛选 |

**响应示例**：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "list": [
      {
        "id": 1,
        "gridNo": "A-01",
        "size": "大",
        "location": "1号楼1层",
        "status": 0,
        "rentPrice": 2.00,
        "createTime": "2026-01-01 10:00:00"
      }
    ],
    "total": 200
  }
}
```

#### 4.4.2 获取格子详情

```
GET /api/v1/storage-grids/{gridId}
```

#### 4.4.3 获取价格配置

```
GET /api/v1/storage-grids/prices
```

**响应示例**：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "prices": [
      {
        "size": "小",
        "pricePerDay": 1.00,
        "pricePerMonth": 25.00
      },
      {
        "size": "中",
        "pricePerDay": 1.50,
        "pricePerMonth": 35.00
      },
      {
        "size": "大",
        "pricePerDay": 2.00,
        "pricePerMonth": 50.00
      }
    ]
  }
}
```

#### 4.4.4 获取我的格子

```
GET /api/v1/storage-grids/my
```

**说明**：获取当前用户租用的格子信息

#### 4.4.5 获取格子状态

```
GET /api/v1/storage-grids/{gridId}/status
```

**响应示例**：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "gridId": 1,
    "isOpen": false,
    "lastOpenTime": "2026-02-20 10:30:00",
    "errorCode": null
  }
}
```

### 4.5 订单管理接口

#### 4.5.1 创建订单

```
POST /api/v1/orders
```

**请求参数**：

```json
{
  "gridId": 1,
  "size": "大",
  "duration": 30
}
```

**响应示例**：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "order": {
      "id": 1,
      "orderNo": "ORD20260227100001",
      "userId": 1,
      "gridId": 1,
      "size": "大",
      "duration": 30,
      "totalAmount": 60.00,
      "paymentStatus": 0,
      "orderStatus": "待支付",
      "startTime": "2026-02-27 00:00:00",
      "endTime": "2026-03-29 00:00:00",
      "createTime": "2026-02-27 10:00:00"
    }
  }
}
```

#### 4.5.2 获取订单列表

```
GET /api/v1/orders
```

**查询参数**：

| 参数 | 类型 | 说明 |
|------|------|------|
| page | int | 页码 |
| pageSize | int | 每页数量 |
| orderStatus | string | 订单状态 |
| paymentStatus | int | 支付状态 |
| startTime | string | 开始时间 |
| endTime | string | 结束时间 |

#### 4.5.3 获取订单详情

```
GET /api/v1/orders/{orderId}
```

#### 4.5.4 续订订单

```
POST /api/v1/orders/{orderId}/renew
```

**请求参数**：

```json
{
  "duration": 30
}
```

#### 4.5.5 取消订单

```
POST /api/v1/orders/{orderId}/cancel
```

**说明**：取消未支付的订单，或申请退订已支付的订单

### 4.6 支付接口

#### 4.6.1 创建支付

```
POST /api/v1/payments
```

**请求参数**：

```json
{
  "orderId": 1,
  "paymentMethod": "微信"
}
```

**响应示例**：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "paymentNo": "PAY20260227100001",
    "qrCodeUrl": "weixin://wxpay/bizpayurl?pr=...",
    "payUrl": "https://wx.tenpay.com/cgi-bin/mmpayweb-bin/checkmweb?..."
  }
}
```

#### 4.6.2 查询支付状态

```
GET /api/v1/payments/{paymentNo}/status
```

#### 4.6.3 获取支付记录

```
GET /api/v1/payments
```

**查询参数**：

| 参数 | 类型 | 说明 |
|------|------|------|
| orderId | int | 订单ID |
| type | string | 类型：payment/refund |

#### 4.6.4 申请退款

```
POST /api/v1/payments/refund
```

**请求参数**：

```json
{
  "orderId": 1,
  "reason": "不需要了"
}
```

### 4.7 消息接口

#### 4.7.1 获取消息列表

```
GET /api/v1/messages
```

**查询参数**：

| 参数 | 类型 | 说明 |
|------|------|------|
| page | int | 页码 |
| pageSize | int | 每页数量 |
| messageType | string | 消息类型 |
| readStatus | boolean | 已读状态 |

#### 4.7.2 标记已读

```
PUT /api/v1/messages/{messageId}/read
```

#### 4.7.3 全部标记已读

```
PUT /api/v1/messages/read-all
```

#### 4.7.4 删除消息

```
DELETE /api/v1/messages/{messageId}
```

#### 4.7.5 获取未读数量

```
GET /api/v1/messages/unread-count
```

### 4.8 管理员接口

#### 4.8.1 获取所有格子状态

```
GET /api/v1/admin/storage-grids/all
```

#### 4.8.2 释放格子

```
POST /api/v1/admin/storage-grids/{gridId}/release
```

**说明**：强制释放占用的格子

#### 4.8.3 更新格子状态

```
PUT /api/v1/admin/storage-grids/{gridId}/status
```

**请求参数**：

```json
{
  "status": 2
}
```

#### 4.8.4 获取所有订单

```
GET /api/v1/admin/orders
```

#### 4.8.5 修改订单状态

```
PUT /api/v1/admin/orders/{orderId}/status
```

**请求参数**：

```json
{
  "status": 4
}
```

#### 4.8.6 获取系统统计

```
GET /api/v1/admin/system/stats
```

**响应示例**：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "totalUsers": 1000,
    "activeUsers": 500,
    "totalOrders": 800,
    "totalRevenue": 50000.00,
    "gridUsage": 75.5
  }
}
```

#### 4.8.7 获取营收数据

```
GET /api/v1/admin/system/revenue
```

**查询参数**：

| 参数 | 类型 | 说明 |
|------|------|------|
| startDate | string | 开始日期 |
| endDate | string | 结束日期 |

#### 4.8.8 发送消息

```
POST /api/v1/admin/messages/send
```

**请求参数**：

```json
{
  "userIds": [1, 2, 3],
  "type": "系统通知",
  "title": "系统维护通知",
  "content": "系统将于今晚22:00-24:00进行维护"
}
```

**说明**：如果不指定userIds，则发送给所有用户

#### 4.8.9 获取消息模板

```
GET /api/v1/admin/messages/templates
```

#### 4.8.10 创建消息模板

```
POST /api/v1/admin/messages/templates
```

---

## 五、安全策略

### 5.1 认证机制

#### 5.1.1 JWT令牌

系统采用JWT(JSON Web Token)进行用户认证，JWT包含以下信息：

```json
{
  "sub": "userId",
  "username": "username",
  "role": 0,
  "iat": 1709000000,
  "exp": 1709086400
}
```

**配置参数**：

| 参数 | 说明 | 默认值 |
|------|------|--------|
| jwt.secret | 密钥 | 随机字符串 |
| jwt.expiration | 有效期 | 24小时 |
| jwt.header | 请求头名称 | Authorization |
| jwt.prefix | Token前缀 | Bearer |

#### 5.1.2 认证流程

1. 用户登录成功后，后端生成JWT Token
2. 前端将Token存储到LocalStorage
3. 每次请求在Header中携带Token
4. 后端验证Token有效性
5. 验证通过后获取用户信息并处理请求

### 5.2 权限控制

#### 5.2.1 角色说明

| 角色值 | 说明 | 权限 |
|--------|------|------|
| 0 | 普通用户 | 查看、租用、订单管理 |
| 1 | 管理员 | 全部权限 |

#### 5.2.2 接口权限

```java
// 用户端接口 - 需要用户权限
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")

// 管理员接口 - 需要管理员权限
@PreAuthorize("hasRole('ADMIN')")
```

### 5.3 数据安全

#### 5.3.1 密码加密

用户密码使用BCrypt算法加密存储，验证时使用BCrypt.matches()方法。

```java
// 密码加密
BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
String encodedPassword = encoder.encode("password123");

// 密码验证
boolean matches = encoder.matches("password123", encodedPassword);
```

#### 5.3.2 敏感信息脱敏

- 手机号：138****8000
- 邮箱：a***@example.com
- 身份证号：110101****1234

### 5.4 接口防护

#### 5.4.1 请求限流

使用Redis实现接口请求限流：

```java
// 同一IP每分钟最多60次请求
String key = "rate_limit:" + ip;
Long count = redisTemplate.opsForValue().increment(key);
if (count == 1) {
    redisTemplate.expire(key, 60, TimeUnit.SECONDS);
}
if (count > 60) {
    throw new BusinessException("请求过于频繁，请稍后再试");
}
```

#### 5.4.2 SQL注入防护

- 使用MyBatis Plus的预编译SQL
- 参数化查询，禁止字符串拼接
- 对特殊字符进行转义

---

## 六、核心业务逻辑

### 6.1 用户注册流程

```
1. 接收注册请求
2. 验证手机验证码
3. 验证用户名唯一性
4. 验证手机号唯一性
5. BCrypt加密密码
6. 保存用户信息
7. 生成操作日志
8. 返回成功响应
```

### 6.2 订单创建流程

```
1. 验证用户登录状态
2. 验证格子可用性
3. 计算订单金额
4. 生成订单号
5. 创建订单记录
6. 返回订单信息供支付
```

### 6.3 支付流程

```
1. 接收支付请求
2. 验证订单状态
3. 调用支付渠道接口
4. 创建支付记录
5. 返回支付参数(二维码/链接)
6. 异步回调更新订单状态
```

### 6.4 续订流程

```
1. 验证原订单状态
2. 计算续订金额
3. 创建续订订单
4. 处理支付
5. 更新格子租用时间
```

### 6.5 退订流程

```
1. 验证订单状态
2. 计算退款金额
3. 发起退款请求
4. 更新订单状态
5. 释放格子资源
6. 发送退款通知
```

### 6.6 消息推送机制

```
1. 触发事件(到期/逾期/退款)
2. 创建消息记录
3. 判断推送方式
4. 发送通知
5. 更新消息状态
```

---

## 七、配置文件

### 7.1 application.yml

```yaml
server:
  port: 8080

spring:
  application:
    name: smart-storage-backend
  
  profiles:
    active: dev
  
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/smart_storage?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: ${DB_PASSWORD}
  
  data:
    redis:
      host: localhost
      port: 6379
      password: ${REDIS_PASSWORD}
      database: 0
  
  jackson:
    date-format: yyyy-MM-dd HH:mm:ss
    time-zone: Asia/Shanghai

mybatis-plus:
  mapper-locations: classpath*:/mapper/**/*.xml
  type-aliases-package: com.smartstorage.entity
  configuration:
    map-underscore-to-camel-case: true
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl

jwt:
  secret: ${JWT_SECRET:your-secret-key-change-in-production}
  expiration: 86400000

logging:
  level:
    com.smartstorage: debug
```

### 7.2 application-dev.yml

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/smart_storage_dev?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: root
  
  data:
    redis:
      host: localhost
      password:

logging:
  level:
    com.smartstorage: debug
```

### 7.3 application-prod.yml

```yaml
spring:
  datasource:
    url: jdbc:mysql://${DB_HOST}:3306/smart_storage?useUnicode=true&characterEncoding=utf8&useSSL=true&serverTimezone=Asia/Shanghai
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
  
  data:
    redis:
      host: ${REDIS_HOST}
      password: ${REDIS_PASSWORD}

jwt:
  secret: ${JWT_SECRET}

logging:
  level:
    com.smartstorage: info
  file:
    name: /var/log/smart-storage/application.log
```

---

## 八、部署方案

### 8.1 Docker部署

#### 8.1.1 Dockerfile

```dockerfile
FROM eclipse-temurin:17-jdk-alpine as build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN apk add --no-cache maven && \
    mvn clean package -DskipTests && \
    mv target/*.jar app.jar

FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

COPY --from=build /app/app.jar .

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
```

#### 8.1.2 docker-compose.yml

```yaml
version: '3.8'

services:
  backend:
    build:
      context: .
      dockerfile: Dockerfile
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=prod
      - DB_HOST=mysql
      - DB_USERNAME=root
      - DB_PASSWORD=${DB_PASSWORD}
      - REDIS_HOST=redis
      - REDIS_PASSWORD=${REDIS_PASSWORD}
      - JWT_SECRET=${JWT_SECRET}
    depends_on:
      mysql:
        condition: service_healthy
      redis:
        condition: service_started
    restart: unless-stopped

  mysql:
    image: mysql:8.0
    ports:
      - "3306:3306"
    environment:
      - MYSQL_ROOT_PASSWORD=${DB_PASSWORD}
      - MYSQL_DATABASE=smart_storage
    volumes:
      - mysql_data:/var/lib/mysql
      - ./init.sql:/docker-entrypoint-initdb.d/init.sql
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
      interval: 10s
      timeout: 5s
      retries: 5
    restart: unless-stopped

  redis:
    image: redis:7-alpine
    ports:
      - "6379:6379"
    command: redis-server --requirepass ${REDIS_PASSWORD}
    volumes:
      - redis_data:/data
    restart: unless-stopped

  nginx:
    image: nginx:alpine
    ports:
      - "80:80"
      - "443:443"
    volumes:
      - ./nginx.conf:/etc/nginx/nginx.conf
      - ./ssl:/etc/nginx/ssl
    depends_on:
      - backend
    restart: unless-stopped

volumes:
  mysql_data:
  redis_data:
```

### 8.2 Nginx配置

```nginx
upstream backend {
    server backend:8080;
}

server {
    listen 80;
    server_name api.smartstorage.cn;
    
    location / {
        proxy_pass http://backend;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        
        # 超时设置
        proxy_connect_timeout 60s;
        proxy_read_timeout 60s;
        proxy_send_timeout 60s;
    }
    
    # 开启Gzip压缩
    gzip on;
    gzip_vary on;
    gzip_min_length 1024;
    gzip_types text/plain text/css application/json application/javascript text/xml application/xml application/xml+rss text/javascript;
}
```

### 8.3 数据库初始化

```sql
-- init.sql

-- 初始化用户表
INSERT INTO user (username, password, real_name, student_id, phone, email, role, status) 
VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '管理员', 'admin001', '13800138000', 'admin@smartstorage.cn', 1, 1);

-- 初始化格子数据
INSERT INTO storage_grid (grid_no, size, location, status, rent_price) VALUES 
('A-01', '大', '1号楼1层', 0, 2.00),
('A-02', '大', '1号楼1层', 0, 2.00),
('B-01', '中', '1号楼2层', 0, 1.50),
('B-02', '中', '1号楼2层', 0, 1.50),
('C-01', '小', '2号楼1层', 0, 1.00),
('C-02', '小', '2号楼1层', 0, 1.00);
```

---

## 九、接口测试示例

### 9.1 登录接口测试

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "user001",
    "password": "password123"
  }'
```

### 9.2 获取用户信息测试

```bash
curl -X GET http://localhost:8080/api/v1/auth/info \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

### 9.3 创建订单测试

```bash
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..." \
  -d '{
    "gridId": 1,
    "size": "大",
    "duration": 30
  }'
```

---

## 附录

### 附录A：Maven依赖

```xml
<dependencies>
    <!-- Spring Boot -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-redis</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>
    
    <!-- MyBatis Plus -->
    <dependency>
        <groupId>com.baomidou</groupId>
        <artifactId>mybatis-plus-spring-boot3-starter</artifactId>
        <version>3.5.5</version>
    </dependency>
    
    <!-- MySQL -->
    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
        <scope>runtime</scope>
    </dependency>
    
    <!-- JWT -->
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-api</artifactId>
        <version>0.11.5</version>
    </dependency>
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-impl</artifactId>
        <version>0.11.5</version>
        <scope>runtime</scope>
    </dependency>
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-jackson</artifactId>
        <version>0.11.5</version>
        <scope>runtime</scope>
    </dependency>
    
    <!-- Lombok -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>
</dependencies>
```

### 附录B：常用命令

```bash
# 编译项目
mvn clean package

# 运行项目
mvn spring-boot:run

# 运行测试
mvn test

# 打包Docker镜像
docker build -t smart-storage-backend:latest .

# 启动服务
docker-compose up -d

# 查看日志
docker-compose logs -f backend

# 停止服务
docker-compose down
```

### 附录C：相关文档

- [Spring Boot 文档](https://spring.io/projects/spring-boot)
- [Spring Security 文档](https://spring.io/projects/spring-security)
- [MyBatis Plus 文档](https://baomidou.com/)
- [JWT 文档](https://jwt.io/)
- [Redis 文档](https://redis.io/)

---

**文档版本**：v1.0  
**更新日期**：2026-02-27  
**维护团队**：智存空间开发团队
