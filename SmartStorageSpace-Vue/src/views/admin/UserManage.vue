<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'
import { useAdminStore } from '@/stores'
import { ElMessage } from 'element-plus'
import SvgIcon from '@/components/icons/SvgIcon.vue'

const adminStore = useAdminStore()
const loading = ref(false)

const statusFilter = ref('')
const roleFilter = ref('')
const showAddDialog = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const newUser = ref({
  username: '',
  password: '',
  realName: '',
  studentId: '',
  phone: '',
  role: 0
})

const statusOptions = [
  { label: '全部', value: '' },
  { label: '正常', value: '1' },
  { label: '禁用', value: '0' }
]

const roleOptions = [
  { label: '全部', value: '' },
  { label: '管理员', value: '1' },
  { label: '普通用户', value: '0' }
]

watch([statusFilter, roleFilter], () => {
  currentPage.value = 1
})

const filteredUsers = computed(() => {
  let users = adminStore.allUsers || []
  users = [...users].sort((a, b) => a.id - b.id)
  if (statusFilter.value !== '') {
    users = users.filter(u => u.status === Number(statusFilter.value))
  }
  if (roleFilter.value !== '') {
    users = users.filter(u => u.role === Number(roleFilter.value))
  }
  total.value = users.length
  const start = (currentPage.value - 1) * pageSize.value
  return users.slice(start, start + pageSize.value)
})

const totalPages = computed(() => Math.ceil(total.value / pageSize.value))

const stats = computed(() => {
  const list = adminStore.allUsers || []
  return {
    total: list.length,
    active: list.filter(u => u.status === 1).length,
    admins: list.filter(u => u.role === 1).length,
    normalUsers: list.filter(u => u.role === 0).length
  }
})

onMounted(async () => {
  loading.value = true
  await adminStore.fetchAllUsers({ pageSize: 100 })
  loading.value = false
})

function handleStatusChange(userId: number, status: number) {
  adminStore.updateUserStatusAction(userId, status)
}

async function handleAddUser() {
  if (!newUser.value.username || !newUser.value.password || !newUser.value.realName) {
    ElMessage.warning('请填写必要信息')
    return
  }
  try {
    await adminStore.createUserAction(newUser.value)
    ElMessage.success('添加成功')
    showAddDialog.value = false
    newUser.value = {
      username: '',
      password: '',
      realName: '',
      studentId: '',
      phone: '',
      role: 0
    }
  } catch (e) {
  }
}

function getAvatar(name: string) {
  return name ? name.charAt(0).toUpperCase() : 'U'
}
</script>

<template>
  <div class="user-manage-page">
    <div class="admin-page-header animate-slide-in-left">
      <div class="header-left">
        <h1>用户管理</h1>
        <p>管理系统用户账户</p>
      </div>
    </div>

    <div class="admin-stats-grid animate-fade-in-up">
      <div class="admin-stat-card">
        <div class="admin-stat-icon primary">
          <SvgIcon name="user" :size="20" />
        </div>
        <div class="admin-stat-content">
          <span class="admin-stat-value primary">{{ stats.total }}</span>
          <span class="admin-stat-label">全部用户</span>
        </div>
      </div>
      <div class="admin-stat-card">
        <div class="admin-stat-icon success">
          <SvgIcon name="check" :size="20" />
        </div>
        <div class="admin-stat-content">
          <span class="admin-stat-value success">{{ stats.active }}</span>
          <span class="admin-stat-label">正常</span>
        </div>
      </div>
      <div class="admin-stat-card">
        <div class="admin-stat-icon danger">
          <SvgIcon name="star" :size="20" />
        </div>
        <div class="admin-stat-content">
          <span class="admin-stat-value danger">{{ stats.admins }}</span>
          <span class="admin-stat-label">管理员</span>
        </div>
      </div>
      <div class="admin-stat-card">
        <div class="admin-stat-icon purple">
          <SvgIcon name="user" :size="20" />
        </div>
        <div class="admin-stat-content">
          <span class="admin-stat-value purple">{{ stats.normalUsers }}</span>
          <span class="admin-stat-label">普通用户</span>
        </div>
      </div>
    </div>

    <div class="admin-toolbar animate-fade-in">
      <div class="admin-capsule-group">
        <button
          v-for="item in statusOptions"
          :key="item.value"
          :class="['admin-capsule-btn', { 'is-active': statusFilter === item.value }]"
          @click="statusFilter = item.value"
        >
          {{ item.label }}
        </button>
      </div>
      <div class="admin-capsule-group">
        <button
          v-for="item in roleOptions"
          :key="item.value"
          :class="['admin-capsule-btn', { 'is-active': roleFilter === item.value }]"
          @click="roleFilter = item.value"
        >
          {{ item.label }}
        </button>
      </div>
      <div class="toolbar-right">
        <button class="admin-action-btn" @click="showAddDialog = true">
          <SvgIcon name="plus" :size="16" />
          添加用户
        </button>
      </div>
    </div>

    <div v-loading="loading" class="user-list-container animate-fade-in-up" style="animation-delay: 100ms;">
      <div
        v-for="(user, index) in filteredUsers"
        :key="user.id"
        class="user-capsule-card"
        :style="{ '--item-index': index }"
      >
        <div class="capsule-left">
          <div class="user-avatar" :class="{ 'is-admin': user.role === 1 }">
            {{ getAvatar(user.realName || user.username) }}
          </div>
          <div class="user-info">
            <div class="user-name">
              <span class="name-text">{{ user.realName || user.username }}</span>
              <span class="username-text">@{{ user.username }}</span>
            </div>
            <div class="user-details">
              <span class="detail-item">
                <SvgIcon name="user" :size="20" />
                {{ user.studentId || '-' }}
              </span>
              <span class="detail-item">
                {{ user.phone || '-' }}
              </span>
            </div>
          </div>
        </div>

        <div class="capsule-right">
          <span :class="['role-tag', user.role === 1 ? 'admin' : 'user']">
            {{ user.role === 1 ? '管理员' : '用户' }}
          </span>
          
          <div class="status-switch" @click.stop>
            <button
              :class="['status-btn', { 'is-active': user.status === 1 }]"
              @click="handleStatusChange(user.id, 1)"
            >
              正常
            </button>
            <button
              :class="['status-btn', { 'is-active': user.status === 0 }]"
              @click="handleStatusChange(user.id, 0)"
            >
              禁用
            </button>
          </div>

          <span class="create-time">
            {{ user.createTime?.replace('T', ' ').substring(0, 10) || '-' }}
          </span>
        </div>
      </div>

      <div v-if="total > pageSize" class="pagination-wrapper">
        <div class="admin-capsule-group">
          <button
            class="admin-capsule-btn"
            :disabled="currentPage === 1"
            @click="currentPage--"
          >
            上一页
          </button>
          <button
            v-for="page in totalPages"
            :key="page"
            :class="['admin-capsule-btn', { 'is-active': currentPage === page }]"
            @click="currentPage = page"
          >
            {{ page }}
          </button>
          <button
            class="admin-capsule-btn"
            :disabled="currentPage === totalPages"
            @click="currentPage++"
          >
            下一页
          </button>
        </div>
      </div>
    </div>

    <div v-if="filteredUsers.length === 0 && !loading" class="admin-empty-state animate-scale-in">
      <div class="empty-icon-wrapper">
        <SvgIcon name="user" :size="48" />
      </div>
      <p class="empty-title">暂无用户</p>
    </div>

    <el-dialog v-model="showAddDialog" title="添加用户" width="480px">
      <el-form :model="newUser" label-width="80px">
        <el-form-item label="用户名" required>
          <el-input v-model="newUser.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" required>
          <el-input v-model="newUser.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="真实姓名" required>
          <el-input v-model="newUser.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="学号">
          <el-input v-model="newUser.studentId" placeholder="请输入学号" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="newUser.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="newUser.role" placeholder="选择角色">
            <el-option :value="0" label="普通用户" />
            <el-option :value="1" label="管理员" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="handleAddUser">添加</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
.user-list-container {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-sm);
}

.user-capsule-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: var(--spacing-md) var(--spacing-lg);
  background: var(--color-card);
  border: 1px solid var(--color-border);
  border-radius: 40px;
  transition: all 0.25s ease;
  animation: fadeInUp 0.4s ease-out both;
  animation-delay: calc(var(--item-index) * 50ms);

  &:hover {
    transform: translateX(4px);
    box-shadow: var(--shadow-md);
    border-color: var(--color-primary-light);
    background: var(--color-background);
  }

  .capsule-left {
    display: flex;
    align-items: center;
    gap: var(--spacing-md);
    flex: 1;
    min-width: 0;
  }

  .user-avatar {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 48px;
    height: 48px;
    min-width: 48px;
    background: linear-gradient(135deg, var(--color-primary), var(--color-primary-light));
    border-radius: 50%;
    color: white;
    font-weight: 600;
    font-size: var(--font-size-lg);

    &.is-admin {
      background: linear-gradient(135deg, #8B5CF6, #A78BFA);
    }
  }

  .user-info {
    flex: 1;
    min-width: 0;
  }

  .user-name {
    display: flex;
    align-items: center;
    gap: var(--spacing-sm);
    margin-bottom: 4px;

    .name-text {
      font-weight: 600;
      color: var(--color-text);
    }

    .username-text {
      font-size: var(--font-size-sm);
      color: var(--color-muted);
    }
  }

  .user-details {
    display: flex;
    align-items: center;
    gap: var(--spacing-md);

    .detail-item {
      display: flex;
      align-items: center;
      gap: 4px;
      font-size: var(--font-size-sm);
      color: var(--color-muted);

      .el-icon {
        font-size: 14px;
      }
    }
  }

  .capsule-right {
    display: flex;
    align-items: center;
    gap: var(--spacing-md);
    flex-shrink: 0;
  }

  .role-tag {
    padding: 6px 16px;
    border-radius: 20px;
    font-size: var(--font-size-sm);
    font-weight: 500;

    &.admin {
      background: rgba(139, 92, 246, 0.15);
      color: #8B5CF6;
    }

    &.user {
      background: rgba(59, 130, 246, 0.15);
      color: var(--color-primary);
    }
  }

  .status-switch {
    display: flex;
    background: var(--color-background);
    border: 1px solid var(--color-border);
    border-radius: 24px;
    padding: 3px;

    .status-btn {
      padding: 6px 14px;
      border: none;
      background: transparent;
      border-radius: 20px;
      font-size: 12px;
      color: var(--color-muted);
      cursor: pointer;
      transition: all 0.2s ease;
      white-space: nowrap;

      &:hover {
        color: var(--color-text);
      }

      &.is-active {
        background: var(--color-success);
        color: white;
      }

      &:first-child.is-active {
        background: var(--color-success);
      }

      &:last-child.is-active {
        background: var(--color-danger);
      }
    }
  }

  .create-time {
    font-size: var(--font-size-sm);
    color: var(--color-muted);
    min-width: 80px;
    text-align: right;
  }
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: var(--spacing-lg);
  padding-bottom: var(--spacing-lg);

  .admin-capsule-group {
    .admin-capsule-btn:disabled {
      opacity: 0.5;
      cursor: not-allowed;
    }
  }
}
</style>
