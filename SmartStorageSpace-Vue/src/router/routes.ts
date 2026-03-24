import type { RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/home/Home.vue'),
    meta: { title: '云巢驿站 CloudNest Hub', public: true }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/user/Login.vue'),
    meta: { title: '登录', public: true }
  },
  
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
        component: () => import('@/views/user/MyService.vue'),
        meta: { title: '我的服务', requiresAuth: true }
      },
      {
        path: 'service/renew-cancel',
        name: 'RenewCancel',
        component: () => import('@/views/user/RenewCancel.vue'),
        meta: { title: '续订/退订', requiresAuth: true }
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
  
  {
    path: '/admin',
    component: () => import('@/components/layout/AppLayout.vue'),
    children: [
      {
        path: 'users',
        name: 'UserManage',
        component: () => import('@/views/admin/UserManage.vue'),
        meta: { title: '用户管理', requiresAuth: true }
      },
      {
        path: 'orders',
        name: 'OrderManage',
        component: () => import('@/views/admin/OrderManage.vue'),
        meta: { title: '订单管理', requiresAuth: true }
      },
      {
        path: 'grids',
        name: 'GridManage',
        component: () => import('@/views/admin/GridManage.vue'),
        meta: { title: '格子管理', requiresAuth: true }
      },
      {
        path: 'system',
        name: 'SystemInfo',
        component: () => import('@/views/admin/SystemInfo.vue'),
        meta: { title: '系统信息', requiresAuth: true }
      },
      {
        path: 'messages',
        name: 'MessagePush',
        component: () => import('@/views/admin/MessagePush.vue'),
        meta: { title: '消息推送', requiresAuth: true }
      },
      {
        path: 'profile',
        name: 'AdminProfile',
        component: () => import('@/views/user/Profile.vue'),
        meta: { title: '个人中心', requiresAuth: true }
      }
    ]
  },
  
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/NotFound.vue'),
    meta: { title: '404' }
  }
]

export default routes
