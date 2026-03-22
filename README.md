# 智存空间系统

<p align="center">
  <img src="https://img.shields.io/badge/Spring%20Boot-3.2.2-green.svg" alt="Spring Boot">
  <img src="https://img.shields.io/badge/Vue-3.4-blue.svg" alt="Vue">
  <img src="https://img.shields.io/badge/TypeScript-5.3-blue.svg" alt="TypeScript">
  <img src="https://img.shields.io/badge/MySQL-8.0-orange.svg" alt="MySQL">
  <img src="https://img.shields.io/badge/License-MIT-yellow.svg" alt="License">
</p>

> **告别宿舍拥挤，智存空间让校园存储更便捷！**

智存空间系统是一款面向高校学生的智能储物空间租赁管理平台，旨在解决学生宿舍空间有限的问题。通过本系统，学生可以轻松预约、租用和管理个人储物格子，管理员可高效地进行格子的分配、续租、退订等操作。

---

## 功能特性

### 学生端功能

| 功能模块 | 说明 |
|---------|------|
| 用户认证 | 支持注册、登录，采用 JWT 无状态认证，保障账户安全 |
| 格子浏览 | 可视化查看所有格子的位置、状态、价格信息 |
| 在线租购 | 选择心仪的格子，一键完成租赁下单 |
| 订单管理 | 查看当前租用中的格子、订单历史记录 |
| 续租/退订 | 支持在线续租储物格子，或申请退订退还剩余费用 |
| 支付记录 | 完整的支付流水查询，记录每一笔消费明细 |
| 消息中心 | 接收系统通知、续租提醒、优惠活动等消息推送 |
| 个人中心 | 管理个人信息、修改密码、查看账户状态 |

### 管理员端功能

| 功能模块 | 说明 |
|---------|------|
| 用户管理 | 查看所有注册用户，禁用/启用异常账户 |
| 订单管理 | 全面监管所有订单，处理异常订单、违规申请 |
| 格子管理 | 格子状态维护、批量初始化、价格配置 |
| 消息推送 | 向指定用户或全体用户发送系统通知 |
| 数据看板 | 实时查看系统运营数据、收入统计、使用率分析 |

---

## 技术架构

### 整体架构

```
┌─────────────────────────────────────────────────────────┐
│                      客户端层                            │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐     │
│  │   Web PC    │  │   平板      │  │   手机      │     │
│  └──────┬──────┘  └──────┬──────┘  └──────┬──────┘     │
└─────────┼────────────────┼────────────────┼─────────────┘
          │                │                │
          └────────────────┼────────────────┘
                           │ HTTP/HTTPS
┌──────────────────────────┼────────────────────────────────┐
│                     前端应用层                            │
│  ┌─────────────────────────────────────────────────────┐ │
│  │           SmartStorageSpace-Vue                      │ │
│  │  Vue 3 + Vite + TypeScript + Element Plus + Pinia  │ │
│  └─────────────────────────────────────────────────────┘ │
└──────────────────────────┬───────────────────────────────┬─┘
                           │ HTTP/REST API
┌──────────────────────────┼───────────────────────────────┼─┐
│                     后端服务层                            │
│  ┌─────────────────────────────────────────────────────┐ │
│  │           SmartStorageSpace-Api                     │ │
│  │  Spring Boot 3.2.2 + MyBatis Plus + JWT + Redis    │ │
│  └─────────────────────────────────────────────────────┘ │
│                          │                               │
│  ┌──────────┐  ┌─────────┴──────┐  ┌──────────────┐    │
│  │  MySQL   │  │     Redis       │  │   JWT Token │    │
│  │  8.0     │  │    Session      │  │  Validation │    │
│  └──────────┘  └─────────────────┘  └──────────────┘    │
└─────────────────────────────────────────────────────────┘
```

### 技术栈详情

#### 前端技术栈

| 技术 | 版本 | 用途 |
|-----|------|------|
| Vue.js | 3.4 | 渐进式JavaScript框架 |
| Vite | 5.1 | 下一代前端构建工具 |
| TypeScript | 5.3 | JavaScript超集，提供类型检查 |
| Element Plus | 2.5 | Vue 3 组件库 |
| Pinia | 2.1 | Vue 3 状态管理库 |
| Vue Router | 4.3 | Vue.js 官方路由管理器 |
| Axios | 1.6 | HTTP 请求库 |
| ECharts | 5.5 | 数据可视化图表库 |
| Tailwind CSS | 3.4 | 原子化CSS框架 |

#### 后端技术栈

| 技术 | 版本 | 用途 |
|-----|------|------|
| Java | 17 | 编程语言 |
| Spring Boot | 3.2.2 | Spring 快速开发框架 |
| MyBatis Plus | 3.5.5 | ORM 框架 |
| MySQL | 8.0 | 关系型数据库 |
| Redis | - | 缓存数据库 / Session 存储 |
| JWT | 0.11.5 | JSON Web Token 认证 |
| Lombok | - | 简化代码的注解库 |

---

## 项目结构

```
SmartStorageSpace/
├── .gitignore                    # Git 忽略配置
├── README.md                     # 项目说明文档
│
├── SmartStorageSpace-Vue/        # 前端项目（Vue 3）
│   ├── src/
│   │   ├── api/                  # API 接口定义
│   │   ├── components/           # Vue 组件
│   │   │   ├── layout/           # 布局组件
│   │   │   ├── business/         # 业务组件
│   │   │   └── admin/            # 管理员组件
│   │   ├── composables/          # 组合式函数
│   │   ├── router/               # 路由配置
│   │   ├── stores/               # Pinia 状态管理
│   │   ├── views/                # 页面视图
│   │   │   ├── user/             # 用户端页面
│   │   │   └── admin/            # 管理员页面
│   │   ├── types/                # TypeScript 类型定义
│   │   └── assets/               # 静态资源
│   ├── package.json
│   ├── vite.config.ts
│   └── tailwind.config.js
│
├── SmartStorageSpace-Api/        # 后端项目（Spring Boot）
│   ├── src/main/java/com/smartstorage/
│   │   ├── config/               # 配置类
│   │   ├── controller/           # 控制器层
│   │   ├── service/              # 业务逻辑层
│   │   ├── mapper/               # 数据访问层
│   │   ├── entity/               # 实体类
│   │   ├── dto/                  # 数据传输对象
│   │   ├── vo/                   # 视图对象
│   │   ├── common/               # 公共组件
│   │   └── security/             # 安全组件
│   ├── src/main/resources/
│   │   ├── application.yml       # 主配置文件
│   │   └── init.sql              # 数据库初始化脚本
│   └── pom.xml
│
├── frontend-dev-guide.md         # 前端开发指南
├── backend-dev-guide.md          # 后端开发指南
└── 智存空间系统技术方案.html       # 技术方案文档
```

---

## 快速开始

### 环境要求

| 环境 | 版本要求 |
|-----|---------|
| JDK | 17+ |
| Maven | 3.6+ |
| Node.js | 18+ |
| npm | 9+ |
| MySQL | 8.0+ |
| Redis | 6.0+ |

### 1. 克隆项目

```bash
git clone https://github.com/your-repo/SmartStorageSpace.git
cd SmartStorageSpace
```

### 2. 配置数据库

```sql
-- 创建数据库
CREATE DATABASE smart_storage DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 导入初始化脚本
SOURCE SmartStorageSpace-Api/src/main/resources/init.sql;
```

### 3. 启动后端服务

```bash
cd SmartStorageSpace-Api

# 修改配置文件中的数据库连接信息
# 编辑 src/main/resources/application.yml

# 启动服务
mvn spring-boot:run

# 或打包后运行
mvn package
java -jar target/smart-storage-api-1.0.0.jar
```

服务地址：http://localhost:8080

### 4. 启动前端项目

```bash
cd SmartStorageSpace-Vue

# 安装依赖
npm install

# 开发模式启动
npm run dev

# 生产环境构建
npm run build
```

访问地址：http://localhost:5173

---

## 数据库设计

### 主要数据表

| 表名 | 说明 |
|-----|------|
| `user` | 用户信息表 |
| `storage_grid` | 储物格子信息表 |
| `order` | 订单表 |
| `payment_record` | 支付记录表 |
| `message` | 消息通知表 |
| `operation_log` | 操作日志表 |

---

## 接口文档

### 用户端接口

| 接口路径 | 方法 | 说明 |
|---------|------|------|
| `/api/auth/login` | POST | 用户登录 |
| `/api/auth/register` | POST | 用户注册 |
| `/api/user/info` | GET | 获取用户信息 |
| `/api/grid/list` | GET | 获取格子列表 |
| `/api/grid/{id}` | GET | 获取格子详情 |
| `/api/order/create` | POST | 创建订单 |
| `/api/order/my` | GET | 我的订单 |
| `/api/payment/history` | GET | 支付记录 |
| `/api/message/list` | GET | 消息列表 |

### 管理员接口

| 接口路径 | 方法 | 说明 |
|---------|------|------|
| `/api/admin/users` | GET | 用户列表 |
| `/api/admin/orders` | GET | 所有订单 |
| `/api/admin/grids` | GET | 格子管理 |
| `/api/admin/message/push` | POST | 推送消息 |

---

## 系统截图

> TODO: 添加系统界面截图

---

## 开发指南

详细的开发指南请参考项目文档：

- [前端开发指南](./frontend-dev-guide.md)
- [后端开发指南](./backend-dev-guide.md)

---

## License

本项目基于 [MIT License](LICENSE) 开源。

---

## 联系方式

- **项目作者**：Wei
- **邮箱**：395742553@qq.com

---

<p align="center">
  <strong>Made with ❤️ for 商丘师范学院</strong>
</p>
