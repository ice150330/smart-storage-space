# 智存空间系统 - 前端开发指南

## 一、项目概述

### 1.1 项目背景

智存空间系统是基于校园储存物品需求而开发的智能存储空间管理系统，旨在解决宿舍空间有限的问题，为商丘师范学院全体学生及教职工提供便捷的物品存储服务。本系统从原微信小程序方案重构为网页系统，支持PC端、平板端及手机端多终端访问，提供更流畅的操作体验。

### 1.2 核心价值

- **时间节省**：帮助学生快速存取物品，减少寻找时间
- **空间扩展**：扩大物品储存空间，优化宿舍环境
- **效率提升**：智能化管理，提升生活幸福感
- **多端支持**：统一的Web应用，支持各种设备访问

### 1.3 目标用户

- 商丘师范学院全体学生
- 商丘师范学院教职工

---

## 二、技术栈说明

### 2.1 核心技术

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.x | 渐进式前端框架，采用Composition API |
| Vite | 5.x | 下一代构建工具，提供极速开发体验 |
| TypeScript | 5.x | JavaScript超集，提供强类型支持 |
| Element Plus | 2.x | Vue 3组件库，提供丰富UI组件 |
| Vue Router | 4.x | 官方路由管理器 |
| Pinia | 2.x | 状态管理库，Vue 3推荐方案 |
| Axios | 1.x | HTTP客户端，用于API调用 |
| ECharts | 5.x | 数据可视化图表库 |

### 2.2 开发工具

| 工具 | 用途 |
|------|------|
| VS Code | 推荐代码编辑器 |
| Vue DevTools | Vue浏览器调试工具 |
| Postman | API接口测试 |
| Figma/Sketch | UI设计稿查看 |

### 2.3 技术优势

1. **极速开发体验**：Vite开发服务器毫秒级启动，热重载迅速
2. **按需编译**：构建速度优于Webpack，生产环境体积更小
3. **Composition API**：提供更好的逻辑复用和代码组织方式
4. **TypeScript支持**：强类型系统提高代码质量和可维护性

---

## 三、项目结构

### 3.1 目录组织

```
SmartStorageSpace-Vue/
├── public/                      # 静态资源
│   └── favicon.ico             # 网站图标
├── src/
│   ├── api/                    # API接口层
│   │   ├── index.ts            # Axios实例配置
│   │   ├── auth.ts             # 认证相关API
│   │   ├── user.ts             # 用户相关API
│   │   ├── storage.ts          # 格子相关API
│   │   ├── order.ts            # 订单相关API
│   │   ├── payment.ts          # 支付相关API
│   │   └── message.ts          # 消息相关API
│   ├── assets/                 # 静态资源
│   │   ├── styles/             # 全局样式
│   │   │   ├── variables.scss  # 样式变量
│   │   │   └── common.scss     # 公共样式
│   │   └── images/             # 图片资源
│   ├── components/             # 公共组件
│   │   ├── common/             # 通用组件
│   │   │   ├── Button.vue
│   │   │   ├── Modal.vue
│   │   │   └── Loading.vue
│   │   ├── layout/             # 布局组件
│   │   │   ├── AppHeader.vue   # 顶部导航
│   │   │   ├── AppSidebar.vue # 侧边栏
│   │   │   └── AppLayout.vue   # 主布局
│   │   └── business/           # 业务组件
│   │       ├── UserCard.vue    # 用户卡片
│   │       ├── StorageGridCard.vue  # 格子卡片
│   │       ├── OrderForm.vue    # 订单表单
│   │       ├── PaymentModal.vue # 支付弹窗
│   │       └── StatusIndicator.vue  # 状态指示器
│   ├── composables/            # 组合式函数
│   │   ├── useAuth.ts          # 认证逻辑
│   │   ├── useStorage.ts       # 格子操作
│   │   ├── useOrder.ts         # 订单操作
│   │   └── usePayment.ts       # 支付操作
│   ├── router/                 # 路由配置
│   │   ├── index.ts            # 路由实例
│   │   ├── routes.ts           # 路由表定义
│   │   └── guards.ts           # 路由守卫
│   ├── stores/                 # Pinia状态管理
│   │   ├── index.ts            # Store实例
│   │   ├── user.ts             # 用户状态
│   │   ├── storage.ts          # 格子状态
│   │   ├── order.ts            # 订单状态
│   │   ├── message.ts          # 消息状态
│   │   └── admin.ts            # 管理员状态
│   ├── views/                  # 页面视图
│   │   ├── user/              # 用户端页面
│   │   │   ├── Login.vue       # 登录/注册页
│   │   │   ├── Profile.vue     # 个人中心页
│   │   │   ├── GridSelect.vue  # 格子选择页
│   │   │   ├── GridOrder.vue   # 格子订购页
│   │   │   ├── GridStatus.vue  # 格子状态查询页
│   │   │   ├── RenewCancel.vue # 续订/退订页
│   │   │   ├── ServiceStatus.vue # 服务状态查看页
│   │   │   ├── PaymentHistory.vue # 支付记录页
│   │   │   └── MessageCenter.vue # 消息中心页
│   │   └── admin/             # 管理员端页面
│   │       ├── UserManage.vue  # 用户管理页
│   │       ├── OrderManage.vue # 订单管理页
│   │       ├── GridManage.vue  # 格子状态管理页
│   │       ├── SystemInfo.vue  # 系统信息查看页
│   │       └── MessagePush.vue # 消息推送管理页
│   ├── utils/                  # 工具函数
│   │   ├── validate.ts         # 表单验证
│   │   ├── format.ts           # 格式化函数
│   │   ├── storage.ts          # 本地存储
│   │   └── request.ts          # 请求工具
│   ├── types/                  # TypeScript类型定义
│   │   ├── index.d.ts         # 全局类型
│   │   ├── user.d.ts          # 用户类型
│   │   ├── storage.d.ts        # 格子类型
│   │   ├── order.d.ts         # 订单类型
│   │   └── api.d.ts           # API类型
│   ├── App.vue                 # 根组件
│   └── main.ts                 # 入口文件
├── .env                        # 环境变量
├── .env.development           # 开发环境配置
├── .env.production            # 生产环境配置
├── index.html                  # HTML模板
├── package.json                # 项目配置
├── tsconfig.json               # TypeScript配置
├── vite.config.ts              # Vite配置
└── README.md                   # 项目说明
```

### 3.2 命名规范

- **组件命名**：采用PascalCase（如 `UserCard.vue`）
- **文件命名**：采用kebab-case（如 `user-card.vue`）
- **目录命名**：采用kebab-case（如 `api/`、`components/`）
- **CSS类名**：采用BEM命名规范或kebab-case

---

## 四、组件设计

### 4.1 公共组件

#### 4.1.1 通用组件

| 组件名称 | 文件路径 | 功能说明 |
|----------|----------|----------|
| Button | components/common/Button.vue | 按钮组件，支持多种样式和状态 |
| Modal | components/common/Modal.vue | 模态框组件，支持自定义标题和内容 |
| Loading | components/common/Loading.vue | 加载状态组件，支持全屏和局部加载 |
| Empty | components/common/Empty.vue | 空状态组件，展示无数据情况 |
| Pagination | components/common/Pagination.vue | 分页组件 |
| Upload | components/common/Upload.vue | 文件上传组件 |

#### 4.1.2 布局组件

| 组件名称 | 文件路径 | 功能说明 |
|----------|----------|----------|
| AppHeader | components/layout/AppHeader.vue | 顶部导航栏，包含 Logo、用户信息、主题切换 |
| AppSidebar | components/layout/AppSidebar.vue | 侧边栏导航，支持折叠展开 |
| AppLayout | components/layout/AppLayout.vue | 主布局容器，集成Header和Sidebar |

#### 4.1.3 业务组件

| 组件名称 | 文件路径 | 功能说明 |
|----------|----------|----------|
| UserCard | components/business/UserCard.vue | 用户信息卡片，展示用户基本信息 |
| StorageGridCard | components/business/StorageGridCard.vue | 格子卡片，展示格子信息和状态 |
| OrderForm | components/business/OrderForm.vue | 订单表单，创建订单的表单组件 |
| PaymentModal | components/business/PaymentModal.vue | 支付弹窗，支付方式选择和支付结果 |
| StatusIndicator | components/business/StatusIndicator.vue | 状态指示器，显示各种状态标签 |

### 4.2 页面组件

#### 4.2.1 用户端页面

| 页面名称 | 路由路径 | 功能说明 |
|----------|----------|----------|
| Login | /login | 登录/注册页，包含身份验证、表单验证、密码找回 |
| Profile | /profile | 个人中心页，信息管理、修改密码、绑定学号 |
| GridSelect | /grid/select | 格子选择页，规格展示、价格对比、实时可用状态 |
| GridOrder | /grid/order | 格子订购页，选择规格/时间、支付确认、扫码支付 |
| GridStatus | /grid/status | 格子状态查询页，开关状态、剩余时间、异常记录 |
| RenewCancel | /service/renew-cancel | 续订/退订页，服务续费、申请退订、退款计算 |
| ServiceStatus | /service/status | 服务状态查看页，剩余时间、到期提醒、历史记录 |
| PaymentHistory | /payment/history | 支付记录页，支付记录、退款记录明细 |
| MessageCenter | /message | 消息中心页，系统消息、到期预警、逾期提示 |

#### 4.2.2 管理员端页面

| 页面名称 | 路由路径 | 功能说明 |
|----------|----------|----------|
| UserManage | /admin/users | 用户管理页，用户列表、状态管理、权限设置 |
| OrderManage | /admin/orders | 订单管理页，订单列表、状态筛选、强制修改 |
| GridManage | /admin/grids | 格子状态管理页，实时状态、占用情况、手动释放 |
| SystemInfo | /admin/system | 系统信息查看页，运营数据、使用率统计、收入报表 |
| MessagePush | /admin/messages | 消息推送管理页，模板配置、批量推送、历史查询 |

### 4.3 组件通信

#### 4.3.1 Props / Emit

```typescript
// 父组件传值给子组件
<template>
  <UserCard :user="userInfo" @refresh="handleRefresh" />
</template>

// 子组件定义
<script setup lang="ts">
interface Props {
  user: UserInfo
}
const props = defineProps<Props>()
const emit = defineEmits<{
  refresh: []
}>()
</script>
```

#### 4.3.2 Provide / Inject

```typescript
// 父组件
<script setup lang="ts">
import { provide } from 'vue'
provide('theme', 'dark')
</script>

// 子组件
<script setup lang="ts">
import { inject } from 'vue'
const theme = inject('theme')
</script>
```

#### 4.3.3 Pinia状态管理

详见第五章「状态管理方案」

---

## 五、状态管理方案

### 5.1 Pinia Store设计

本系统采用Pinia作为状态管理库，根据业务功能划分以下Store模块：

#### 5.1.1 UserStore（用户状态）

```typescript
// stores/user.ts
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { User, LoginForm, RegisterForm } from '@/types/user'
import { login, logout, getUserInfo, updateUserInfo } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  // State
  const token = ref<string>('')
  const userInfo = ref<User | null>(null)
  const isLoggedIn = computed(() => !!token.value)
  
  // Actions
  async function loginAction(form: LoginForm) {
    const res = await login(form)
    token.value = res.data.token
    userInfo.value = res.data.user
    // 存储到本地存储
    localStorage.setItem('token', res.data.token)
  }
  
  async function logoutAction() {
    await logout()
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
  }
  
  async function fetchUserInfo() {
    const res = await getUserInfo()
    userInfo.value = res.data
  }
  
  return {
    token,
    userInfo,
    isLoggedIn,
    loginAction,
    logoutAction,
    fetchUserInfo
  }
})
```

**状态说明**：
- `token`：用户登录令牌
- `userInfo`：用户详细信息（ID、用户名、姓名、学号、手机号、邮箱、角色、状态）
- `isLoggedIn`：计算属性，判断是否已登录

#### 5.1.2 StorageStore（格子状态）

```typescript
// stores/storage.ts
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { StorageGrid } from '@/types/storage'
import { getGridList, getGridDetail, getGridPrices } from '@/api/storage'

export const useStorageStore = defineStore('storage', () => {
  // State
  const gridList = ref<StorageGrid[]>([])
  const selectedGrid = ref<StorageGrid | null>(null)
  const gridPrices = ref<GridPrice[]>([])
  const filters = ref({
    size: '' as string,
    status: '' as string,
    location: '' as string
  })
  
  // Getters
  const availableGrids = computed(() => 
    gridList.value.filter(g => g.status === 0)
  )
  
  const occupiedGrids = computed(() =>
    gridList.value.filter(g => g.status === 1)
  )
  
  // Actions
  async function fetchGridList(params?: GridQueryParams) {
    const res = await getGridList(params)
    gridList.value = res.data.list
  }
  
  async function fetchGridPrices() {
    const res = await getGridPrices()
    gridPrices.value = res.data
  }
  
  function selectGrid(grid: StorageGrid) {
    selectedGrid.value = grid
  }
  
  function clearSelection() {
    selectedGrid.value = null
  }
  
  return {
    gridList,
    selectedGrid,
    gridPrices,
    filters,
    availableGrids,
    occupiedGrids,
    fetchGridList,
    fetchGridPrices,
    selectGrid,
    clearSelection
  }
})
```

**状态说明**：
- `gridList`：格子列表数据
- `selectedGrid`：当前选中的格子
- `gridPrices`：格子价格配置
- `filters`：格子筛选条件

#### 5.1.3 OrderStore（订单状态）

```typescript
// stores/order.ts
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { Order, CreateOrderParams } from '@/types/order'
import { createOrder, getOrderList, getOrderDetail, renewOrder, cancelOrder } from '@/api/order'

export const useOrderStore = defineStore('order', () => {
  // State
  const orderList = ref<Order[]>([])
  const currentOrder = ref<Order | null>(null)
  const orderParams = ref<CreateOrderParams>({
    gridId: 0,
    size: '',
    duration: 30
  })
  
  // Getters
  const activeOrders = computed(() =>
    orderList.value.filter(o => o.orderStatus === '使用中')
  )
  
  const pendingOrders = computed(() =>
    orderList.value.filter(o => o.orderStatus === '待支付')
  )
  
  const orderHistory = computed(() =>
    orderList.value.filter(o => 
      o.orderStatus === '已完成' || o.orderStatus === '已退订'
    )
  )
  
  // Actions
  async function createOrderAction(params: CreateOrderParams) {
    const res = await createOrder(params)
    currentOrder.value = res.data
    return res.data
  }
  
  async function fetchOrderList(params?: OrderQueryParams) {
    const res = await getOrderList(params)
    orderList.value = res.data.list
  }
  
  async function renewOrderAction(orderId: number, duration: number) {
    await renewOrder({ orderId, duration })
    await fetchOrderList()
  }
  
  async function cancelOrderAction(orderId: number) {
    await cancelOrder({ orderId })
    await fetchOrderList()
  }
  
  return {
    orderList,
    currentOrder,
    orderParams,
    activeOrders,
    pendingOrders,
    orderHistory,
    createOrderAction,
    fetchOrderList,
    renewOrderAction,
    cancelOrderAction
  }
})
```

**状态说明**：
- `orderList`：订单列表数据
- `currentOrder`：当前查看的订单
- `orderParams`：创建订单的参数

#### 5.1.4 MessageStore（消息状态）

```typescript
// stores/message.ts
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { Message } from '@/types/message'
import { getMessageList, markAsRead, markAllAsRead, deleteMessage } from '@/api/message'

export const useMessageStore = defineStore('message', () => {
  // State
  const messageList = ref<Message[]>([])
  const unreadCount = computed(() => 
    messageList.value.filter(m => !m.readStatus).length
  )
  
  // Actions
  async function fetchMessageList() {
    const res = await getMessageList()
    messageList.value = res.data.list
  }
  
  async function markRead(messageId: number) {
    await markAsRead(messageId)
    const msg = messageList.value.find(m => m.id === messageId)
    if (msg) msg.readStatus = true
  }
  
  async function markAllRead() {
    await markAllAsRead()
    messageList.value.forEach(m => m.readStatus = true)
  }
  
  return {
    messageList,
    unreadCount,
    fetchMessageList,
    markRead,
    markAllRead
  }
})
```

**状态说明**：
- `messageList`：消息列表
- `unreadCount`：未读消息数量

#### 5.1.5 AdminStore（管理员状态）

```typescript
// stores/admin.ts
import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { SystemStats, GridStatus } from '@/types/admin'
import { getSystemStats, getAllGridStatus, releaseGrid, updateUserStatus } from '@/api/admin'

export const useAdminStore = defineStore('admin', () => {
  // State
  const systemStats = ref<SystemStats>({
    totalUsers: 0,
    activeUsers: 0,
    totalOrders: 0,
    totalRevenue: 0,
    gridUsage: 0
  })
  const allGridStatus = ref<GridStatus[]>([])
  
  // Actions
  async function fetchSystemStats() {
    const res = await getSystemStats()
    systemStats.value = res.data
  }
  
  async function fetchAllGridStatus() {
    const res = await getAllGridStatus()
    allGridStatus.value = res.data
  }
  
  async function releaseGridAction(gridId: number) {
    await releaseGrid(gridId)
    await fetchAllGridStatus()
  }
  
  async function updateUserStatusAction(userId: number, status: number) {
    await updateUserStatus({ userId, status })
  }
  
  return {
    systemStats,
    allGridStatus,
    fetchSystemStats,
    fetchAllGridStatus,
    releaseGridAction,
    updateUserStatusAction
  }
})
```

**状态说明**：
- `systemStats`：系统统计数据
- `allGridStatus`：所有格子状态

### 5.2 Store使用示例

```typescript
<script setup lang="ts">
import { useUserStore } from '@/stores/user'
import { useStorageStore } from '@/stores/storage'
import { onMounted } from 'vue'

const userStore = useUserStore()
const storageStore = useStorageStore()

onMounted(async () => {
  if (userStore.isLoggedIn) {
    await userStore.fetchUserInfo()
    await storageStore.fetchGridList()
  }
})
</script>

<template>
  <div>
    <h1>欢迎，{{ userStore.userInfo?.realName }}</h1>
    <p>当前可用格子：{{ storageStore.availableGrids.length }}</p>
  </div>
</template>
```

---

## 六、路由配置

### 6.1 路由表定义

```typescript
// router/routes.ts
import type { RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  // 公开路由
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/user/Login.vue'),
    meta: { title: '登录', public: true }
  },
  
  // 用户端路由
  {
    path: '/',
    component: () => import('@/components/layout/AppLayout.vue'),
    children: [
      {
        path: '',
        redirect: '/grid/select'
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/user/Profile.vue'),
        meta: { title: '个人中心', requiresAuth: true }
      },
      {
        path: 'grid/select',
        name: 'GridSelect',
        component: () => import('@/views/user/GridSelect.vue'),
        meta: { title: '选择格子', requiresAuth: true }
      },
      {
        path: 'grid/order',
        name: 'GridOrder',
        component: () => import('@/views/user/GridOrder.vue'),
        meta: { title: '订购格子', requiresAuth: true }
      },
      {
        path: 'grid/status',
        name: 'GridStatus',
        component: () => import('@/views/user/GridStatus.vue'),
        meta: { title: '格子状态', requiresAuth: true }
      },
      {
        path: 'service/renew-cancel',
        name: 'RenewCancel',
        component: () => import('@/views/user/RenewCancel.vue'),
        meta: { title: '续订/退订', requiresAuth: true }
      },
      {
        path: 'service/status',
        name: 'ServiceStatus',
        component: () => import('@/views/user/ServiceStatus.vue'),
        meta: { title: '服务状态', requiresAuth: true }
      },
      {
        path: 'payment/history',
        name: 'PaymentHistory',
        component: () => import('@/views/user/PaymentHistory.vue'),
        meta: { title: '支付记录', requiresAuth: true }
      },
      {
        path: 'message',
        name: 'MessageCenter',
        component: () => import('@/views/user/MessageCenter.vue'),
        meta: { title: '消息中心', requiresAuth: true }
      }
    ]
  },
  
  // 管理员端路由
  {
    path: '/admin',
    component: () => import('@/components/layout/AppLayout.vue'),
    children: [
      {
        path: 'users',
        name: 'UserManage',
        component: () => import('@/views/admin/UserManage.vue'),
        meta: { title: '用户管理', requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'orders',
        name: 'OrderManage',
        component: () => import('@/views/admin/OrderManage.vue'),
        meta: { title: '订单管理', requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'grids',
        name: 'GridManage',
        component: () => import('@/views/admin/GridManage.vue'),
        meta: { title: '格子管理', requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'system',
        name: 'SystemInfo',
        component: () => import('@/views/admin/SystemInfo.vue'),
        meta: { title: '系统信息', requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'messages',
        name: 'MessagePush',
        component: () => import('@/views/admin/MessagePush.vue'),
        meta: { title: '消息推送', requiresAuth: true, requiresAdmin: true }
      }
    ]
  },
  
  // 404路由
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/NotFound.vue'),
    meta: { title: '404' }
  }
]

export default routes
```

### 6.2 路由守卫

```typescript
// router/guards.ts
import type { NavigationGuardNext, RouteLocationNormalized } from 'vue-router'
import { useUserStore } from '@/stores/user'

export function setupGuards(router: Router) {
  router.beforeEach(async (
    to: RouteLocationNormalized,
    from: RouteLocationNormalized,
    next: NavigationGuardNext
  ) => {
    const userStore = useUserStore()
    
    // 设置页面标题
    document.title = `${to.meta.title || '智存空间'} - 智存空间`
    
    // 公开路由直接放行
    if (to.meta.public) {
      return next()
    }
    
    // 需要登录的路由
    if (to.meta.requiresAuth) {
      // 检查登录状态
      if (!userStore.isLoggedIn) {
        const token = localStorage.getItem('token')
        if (token) {
          try {
            await userStore.fetchUserInfo()
          } catch {
            return next({ name: 'Login', query: { redirect: to.fullPath } })
          }
        } else {
          return next({ name: 'Login', query: { redirect: to.fullPath } })
        }
      }
      
      // 需要管理员权限的路由
      if (to.meta.requiresAdmin) {
        if (userStore.userInfo?.role !== 1) {
          return next({ name: 'GridSelect' })
        }
      }
    }
    
    next()
  })
  
  router.afterEach((to) => {
    // 滚动到页面顶部
    window.scrollTo(0, 0)
  })
}
```

---

## 七、API接口调用

### 7.1 Axios实例配置

```typescript
// api/index.ts
import axios, { AxiosInstance, AxiosRequestConfig, AxiosResponse } from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import router from '@/router'

const service: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api/v1',
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
service.interceptors.request.use(
  (config) => {
    const userStore = useUserStore()
    if (userStore.token) {
      config.headers.Authorization = `Bearer ${userStore.token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  (response: AxiosResponse) => {
    const res = response.data
    
    if (res.code === 200) {
      return res
    }
    
    // token过期
    if (res.code === 401) {
      const userStore = useUserStore()
      userStore.logoutAction()
      router.push('/login')
      return Promise.reject(new Error(res.message || '登录已过期'))
    }
    
    // 其他错误
    ElMessage.error(res.message || '请求失败')
    return Promise.reject(new Error(res.message || '请求失败'))
  },
  (error) => {
    ElMessage.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

export default service
```

### 7.2 认证相关API

#### 7.2.1 用户登录

```typescript
// api/auth.ts
import request from './index'
import type { User, LoginForm, RegisterForm, AuthResponse } from '@/types/user'

export function login(data: LoginForm) {
  return request<AuthResponse>({
    url: '/auth/login',
    method: 'POST',
    data
  })
}

export function register(data: RegisterForm) {
  return request<AuthResponse>({
    url: '/auth/register',
    method: 'POST',
    data
  })
}

export function logout() {
  return request({
    url: '/auth/logout',
    method: 'POST'
  })
}

export function getUserInfo() {
  return request<{ user: User }>({
    url: '/auth/info',
    method: 'GET'
  })
}

export function sendVerifyCode(phone: string) {
  return request({
    url: '/auth/send-code',
    method: 'POST',
    data: { phone }
  })
}

export function resetPassword(data: { phone: string; code: string; password: string }) {
  return request({
    url: '/auth/reset-password',
    method: 'POST',
    data
  })
}
```

### 7.3 用户相关API

```typescript
// api/user.ts
import request from './index'
import type { User, UpdateUserParams, UserQueryParams } from '@/types/user'

export function getUserList(params: UserQueryParams) {
  return request<{ list: User[]; total: number }>({
    url: '/users',
    method: 'GET',
    params
  })
}

export function getUserDetail(userId: number) {
  return request<{ user: User }>({
    url: `/users/${userId}`,
    method: 'GET'
  })
}

export function updateUserInfo(userId: number, data: UpdateUserParams) {
  return request({
    url: `/users/${userId}`,
    method: 'PUT',
    data
  })
}

export function updateUserStatus(userId: number, status: number) {
  return request({
    url: `/users/${userId}/status`,
    method: 'PUT',
    data: { status }
  })
}

export function changePassword(data: { oldPassword: string; newPassword: string }) {
  return request({
    url: '/users/password',
    method: 'PUT',
    data
  })
}

export function bindStudentId(data: { studentId: string }) {
  return request({
    url: '/users/bind-student-id',
    method: 'POST',
    data
  })
}
```

### 7.4 格子相关API

```typescript
// api/storage.ts
import request from './index'
import type { StorageGrid, GridQueryParams, GridPrice } from '@/types/storage'

export function getGridList(params?: GridQueryParams) {
  return request<{ list: StorageGrid[]; total: number }>({
    url: '/storage-grids',
    method: 'GET',
    params
  })
}

export function getGridDetail(gridId: number) {
  return request<{ grid: StorageGrid }>({
    url: `/storage-grids/${gridId}`,
    method: 'GET'
  })
}

export function getGridPrices() {
  return request<{ prices: GridPrice[] }>({
    url: '/storage-grids/prices',
    method: 'GET'
  })
}

export function getMyGrid() {
  return request<{ grid: StorageGrid | null }>({
    url: '/storage-grids/my',
    method: 'GET'
  })
}

export function getGridStatus(gridId: number) {
  return request<{ status: GridStatus }>({
    url: `/storage-grids/${gridId}/status`,
    method: 'GET'
  })
}

// 管理员接口
export function getAllGridStatus() {
  return request<{ grids: StorageGrid[] }>({
    url: '/admin/storage-grids/all',
    method: 'GET'
  })
}

export function releaseGrid(gridId: number) {
  return request({
    url: `/admin/storage-grids/${gridId}/release`,
    method: 'POST'
  })
}

export function updateGridStatus(gridId: number, status: number) {
  return request({
    url: `/admin/storage-grids/${gridId}/status`,
    method: 'PUT',
    data: { status }
  })
}
```

### 7.5 订单相关API

```typescript
// api/order.ts
import request from './index'
import type { Order, CreateOrderParams, OrderQueryParams } from '@/types/order'

export function createOrder(data: CreateOrderParams) {
  return request<{ order: Order }>({
    url: '/orders',
    method: 'POST',
    data
  })
}

export function getOrderList(params?: OrderQueryParams) {
  return request<{ list: Order[]; total: number }>({
    url: '/orders',
    method: 'GET',
    params
  })
}

export function getOrderDetail(orderId: number) {
  return request<{ order: Order }>({
    url: `/orders/${orderId}`,
    method: 'GET'
  })
}

export function renewOrder(data: { orderId: number; duration: number }) {
  return request<{ order: Order }>({
    url: `/orders/${data.orderId}/renew`,
    method: 'POST',
    data: { duration: data.duration }
  })
}

export function cancelOrder(data: { orderId: number }) {
  return request({
    url: `/orders/${data.orderId}/cancel`,
    method: 'POST'
  })
}

// 管理员接口
export function getAllOrders(params?: OrderQueryParams) {
  return request<{ list: Order[]; total: number }>({
    url: '/admin/orders',
    method: 'GET',
    params
  })
}

export function updateOrderStatus(orderId: number, status: number) {
  return request({
    url: `/admin/orders/${orderId}/status`,
    method: 'PUT',
    data: { status }
  })
}
```

### 7.6 支付相关API

```typescript
// api/payment.ts
import request from './index'
import type { PaymentRecord, PaymentParams, PayResult } from '@/types/payment'

export function createPayment(data: PaymentParams) {
  return request<PayResult>({
    url: '/payments',
    method: 'POST',
    data
  })
}

export function getPaymentStatus(paymentNo: string) {
  return request<{ status: number; payment: PaymentRecord }>({
    url: `/payments/${paymentNo}/status`,
    method: 'GET'
  })
}

export function getPaymentList(params?: { orderId?: number; type?: string }) {
  return request<{ list: PaymentRecord[]; total: number }>({
    url: '/payments',
    method: 'GET',
    params
  })
}

export function getPaymentDetail(paymentId: number) {
  return request<{ payment: PaymentRecord }>({
    url: `/payments/${paymentId}`,
    method: 'GET'
  })
}

export function applyRefund(data: { orderId: number; reason: string }) {
  return request({
    url: '/payments/refund',
    method: 'POST',
    data
  })
}
```

### 7.7 消息相关API

```typescript
// api/message.ts
import request from './index'
import type { Message, MessageQueryParams } from '@/types/message'

export function getMessageList(params?: MessageQueryParams) {
  return request<{ list: Message[]; total: number }>({
    url: '/messages',
    method: 'GET',
    params
  })
}

export function getUnreadCount() {
  return request<{ count: number }>({
    url: '/messages/unread-count',
    method: 'GET'
  })
}

export function markAsRead(messageId: number) {
  return request({
    url: `/messages/${messageId}/read`,
    method: 'PUT'
  })
}

export function markAllAsRead() {
  return request({
    url: '/messages/read-all',
    method: 'PUT'
  })
}

export function deleteMessage(messageId: number) {
  return request({
    url: `/messages/${messageId}`,
    method: 'DELETE'
  })
}

// 管理员接口
export function sendMessage(data: { userIds?: number[]; type: string; title: string; content: string }) {
  return request({
    url: '/admin/messages/send',
    method: 'POST',
    data
  })
}

export function getMessageTemplates() {
  return request<{ templates: MessageTemplate[] }>({
    url: '/admin/messages/templates',
    method: 'GET'
  })
}

export function createMessageTemplate(data: { name: string; type: string; title: string; content: string }) {
  return request({
    url: '/admin/messages/templates',
    method: 'POST',
    data
  })
}

export function getMessageHistory(params: { userId?: number; type?: string; startTime?: string; endTime?: string }) {
  return request<{ list: Message[] }>({
    url: '/admin/messages/history',
    method: 'GET',
    params
  })
}
```

### 7.8 系统统计API

```typescript
// api/admin.ts
import request from './index'
import type { SystemStats, RevenueData, UserStats } from '@/types/admin'

export function getSystemStats() {
  return request<SystemStats>({
    url: '/admin/system/stats',
    method: 'GET'
  })
}

export function getRevenueData(params: { startDate: string; endDate: string }) {
  return request<{ data: RevenueData[] }>({
    url: '/admin/system/revenue',
    method: 'GET',
    params
  })
}

export function getUserStats(params?: { startDate?: string; endDate?: string }) {
  return request<{ stats: UserStats }>({
    url: '/admin/system/users/stats',
    method: 'GET',
    params
  })
}

export function getGridUsageStats() {
  return request<{ usage: GridUsageStats }>({
    url: '/admin/system/grids/usage',
    method: 'GET'
  })
}
```

---

## 八、类型定义

### 8.1 用户类型

```typescript
// types/user.d.ts

export interface User {
  id: number
  username: string
  realName: string
  studentId: string
  phone: string
  email: string
  role: number  // 0: 用户, 1: 管理员
  status: number  // 0: 禁用, 1: 正常
  createTime: string
  updateTime: string
}

export interface LoginForm {
  username: string
  password: string
}

export interface RegisterForm {
  username: string
  password: string
  realName: string
  studentId: string
  phone: string
  email?: string
  verifyCode: string
}

export interface AuthResponse {
  token: string
  user: User
}

export interface UpdateUserParams {
  realName?: string
  phone?: string
  email?: string
}

export interface UserQueryParams {
  page?: number
  pageSize?: number
  keyword?: string
  role?: number
  status?: number
}
```

### 8.2 格子类型

```typescript
// types/storage.d.ts

export interface StorageGrid {
  id: number
  gridNo: string
  size: '大' | '中' | '小'
  location: string
  status: 0 | 1 | 2  // 0: 空闲, 1: 占用, 2: 维护
  rentPrice: number
  currentUserId?: number
  startTime?: string
  endTime?: string
  createTime: string
}

export interface GridPrice {
  size: string
  pricePerDay: number
  pricePerWeek?: number
  pricePerMonth: number
}

export interface GridQueryParams {
  page?: number
  pageSize?: number
  size?: string
  status?: number
  location?: string
}

export interface GridStatus {
  gridId: number
  isOpen: boolean
  lastOpenTime?: string
  errorCode?: string
}
```

### 8.3 订单类型

```typescript
// types/order.d.ts

export interface Order {
  id: number
  orderNo: string
  userId: number
  gridId: number
  size: string
  duration: number
  totalAmount: number
  paymentStatus: 0 | 1  // 0: 未付, 1: 已付
  orderStatus: '待支付' | '已支付' | '使用中' | '已完成' | '已退订'
  startTime: string
  endTime: string
  refundAmount?: number
  refundTime?: string
  createTime: string
  updateTime: string
}

export interface CreateOrderParams {
  gridId: number
  size: string
  duration: number
}

export interface OrderQueryParams {
  page?: number
  pageSize?: number
  orderStatus?: string
  paymentStatus?: number
  startTime?: string
  endTime?: string
}
```

### 8.4 支付类型

```typescript
// types/payment.d.ts

export interface PaymentRecord {
  id: number
  orderId: number
  paymentNo: string
  paymentMethod: '微信' | '支付宝'
  paymentAmount: number
  paymentStatus: number
  paymentTime?: string
  refundNo?: string
  refundAmount?: number
  refundTime?: string
}

export interface PaymentParams {
  orderId: number
  paymentMethod: '微信' | '支付宝'
}

export interface PayResult {
  paymentNo: string
  qrCodeUrl?: string  // 扫码支付二维码
  payUrl?: string     // H5支付链接
}
```

### 8.5 消息类型

```typescript
// types/message.d.ts

export interface Message {
  id: number
  userId: number
  messageType: '到期提醒' | '逾期提示' | '退款成功' | '系统通知'
  title: string
  content: string
  readStatus: boolean
  sendTime: string
}

export interface MessageQueryParams {
  page?: number
  pageSize?: number
  messageType?: string
  readStatus?: boolean
}

export interface MessageTemplate {
  id: number
  name: string
  type: string
  title: string
  content: string
}
```

### 8.6 管理端类型

```typescript
// types/admin.d.ts

export interface SystemStats {
  totalUsers: number
  activeUsers: number
  totalOrders: number
  totalRevenue: number
  gridUsage: number
}

export interface RevenueData {
  date: string
  amount: number
  count: number
}

export interface UserStats {
  todayRegister: number
  weekRegister: number
  monthRegister: number
  totalActive: number
}

export interface GridUsageStats {
  total: number
  occupied: number
  available: number
  usageRate: number
}
```

---

## 九、开发规范

### 9.1 代码规范

#### 9.1.1 TypeScript规范

- 启用严格模式
- 所有接口和类型必须定义在 `types/` 目录
- 优先使用类型推断，避免过度类型标注
- 使用 `interface` 定义对象类型，使用 `type` 定义联合类型和别名

```typescript
// Good
interface User {
  id: number
  name: string
}
type OrderStatus = 'pending' | 'paid' | 'completed'

// Avoid
const user: { id: number; name: string } = { id: 1, name: 'Tom' }
```

#### 9.1.2 Vue组件规范

- 使用 `<script setup lang="ts">` 语法
- 组件名采用 PascalCase
- Props 必须定义类型和默认值
- Emit 必须使用类型化定义

```typescript
// Good
<script setup lang="ts">
interface Props {
  title: string
  disabled?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  disabled: false
})

const emit = defineEmits<{
  confirm: []
  cancel: [reason: string]
}>()
</script>
```

#### 9.1.3 样式规范

- 使用 SCSS 预处理器
- 采用 BEM 命名规范或 CSS Modules
- 避免使用行内样式
- 颜色、字体等使用 CSS 变量

```scss
// Good
.block {
  &__element {
    &--modifier {
      color: var(--primary-color);
    }
  }
}
```

### 9.2 Git提交规范

#### 9.2.1 提交信息格式

```
<type>(<scope>): <subject>

<body>

<footer>
```

**Type类型**：

| 类型 | 说明 |
|------|------|
| feat | 新功能 |
| fix | Bug修复 |
| docs | 文档更新 |
| style | 代码格式 |
| refactor | 重构 |
| perf | 性能优化 |
| test | 测试相关 |
| chore | 构建/工具 |

**示例**：

```
feat(order): 添加订单创建功能

- 支持选择格子和租期
- 集成支付流程
- 订单状态管理

Closes #123
```

#### 9.2.2 分支命名规范

- `feature/` - 新功能分支
- `fix/` - Bug修复分支
- `hotfix/` - 紧急修复分支
- `refactor/` - 重构分支

示例：`feature/user-auth`、`fix/order-status-bug`

### 9.3 接口规范

- 所有API请求使用 `api/` 目录下的封装方法
- 响应数据必须进行类型定义
- 错误处理统一在 Axios 拦截器中处理
- 敏感信息不得在代码中硬编码

---

## 十、构建与部署

### 10.1 环境配置

#### 10.1.1 开发环境 (.env.development)

```env
VITE_API_BASE_URL=http://localhost:8080/api/v1
VITE_APP_TITLE=智存空间
VITE_APP_ENV=development
```

#### 10.1.2 生产环境 (.env.production)

```env
VITE_API_BASE_URL=https://api.smartstorage.cn/api/v1
VITE_APP_TITLE=智存空间
VITE_APP_ENV=production
```

### 10.2 Vite配置

```typescript
// vite.config.ts
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'
import { resolve } from 'path'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src')
    }
  },
  server: {
    port: 3000,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  },
  build: {
    outDir: 'dist',
    assetsDir: 'assets',
    sourcemap: false,
    rollupOptions: {
      output: {
        manualChunks: {
          'element-plus': ['element-plus'],
          'echarts': ['echarts']
        }
      }
    }
  }
})
```

### 10.3 构建命令

```bash
# 开发环境
npm run dev

# 生产环境构建
npm run build

# 生产环境预览
npm run preview

# 代码检查
npm run lint

# 类型检查
npm run type-check
```

### 10.4 Docker部署

```dockerfile
# Dockerfile
FROM node:18-alpine as build-stage

WORKDIR /app

COPY package*.json ./
RUN npm install

COPY . .
RUN npm run build

# 生产环境
FROM nginx:alpine as production-stage

COPY --from=build-stage /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
```

```nginx
# nginx.conf
server {
    listen 80;
    server_name _;
    root /usr/share/nginx/html;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;
    }

    location /api {
        proxy_pass http://backend:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }

    gzip on;
    gzip_types text/plain text/css application/json application/javascript;
    gzip_min_length 1024;
}
```

```yaml
# docker-compose.yml
version: '3.8'

services:
  frontend:
    build:
      context: .
      dockerfile: Dockerfile
    ports:
      - "80:80"
    depends_on:
      - backend

  backend:
    image: smart-storage-backend:latest
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=prod
    depends_on:
      - mysql
      - redis

  mysql:
    image: mysql:8.0
    ports:
      - "3306:3306"
    environment:
      - MYSQL_ROOT_PASSWORD=your_password
      - MYSQL_DATABASE=smart_storage

  redis:
    image: redis:7-alpine
    ports:
      - "6379:6379"
```

---

## 附录

### 附录A：常用命令

```bash
# 安装依赖
npm install

# 启动开发服务器
npm run dev

# 构建生产版本
npm run build

# 运行测试
npm run test

# 代码格式化
npm run format

# 代码检查
npm run lint
```

### 附录B：浏览器支持

| 浏览器 | 最低版本 |
|--------|----------|
| Chrome | 90+ |
| Firefox | 88+ |
| Safari | 14+ |
| Edge | 90+ |

### 附录C：相关文档

- [Vue 3 文档](https://vuejs.org/)
- [Vite 文档](https://vitejs.dev/)
- [Element Plus 文档](https://element-plus.org/)
- [Pinia 文档](https://pinia.vuejs.org/)
- [TypeScript 文档](https://www.typescriptlang.org/)

---

**文档版本**：v1.0  
**更新日期**：2026-02-27  
**维护团队**：智存空间开发团队
