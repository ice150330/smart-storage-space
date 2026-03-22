<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores'
import { useTheme } from '@/composables/useTheme'
import UserCard from '@/components/business/UserCard.vue'
import SvgIcon from '@/components/icons/SvgIcon.vue'

const router = useRouter()
const userStore = useUserStore()
const { theme, setTheme } = useTheme()
const loading = ref(false)

onMounted(async () => {
  loading.value = true
  await userStore.fetchUserInfo()
  loading.value = false
})

function handleLogout() {
  userStore.logoutAction()
  router.push('/login')
}
</script>

<template>
  <div class="profile-page">
    <div class="page-header animate-slide-in-left">
      <h1>个人中心</h1>
      <p>查看和修改个人信息</p>
    </div>

    <div v-loading="loading" class="page-content">
      <UserCard v-if="userStore.userInfo" :user="userStore.userInfo" class="animate-scale-in" />

      <div class="card settings-card animate-slide-in-left" style="animation-delay: 100ms;">
        <div class="card-header">
          <SvgIcon name="bell" />
          <h3>偏好设置</h3>
        </div>
        
        <div class="setting-item">
          <div class="setting-info">
            <span class="setting-label">主题模式</span>
            <span class="setting-desc">选择您喜欢的主题风格</span>
          </div>
          <div class="admin-capsule-group">
            <button
              :class="['admin-capsule-btn', { 'is-active': theme === 'light' }]"
              @click="setTheme('light')"
            >
              <SvgIcon name="sunny" :size="16" />
              <span>浅色</span>
            </button>
            <button
              :class="['admin-capsule-btn', { 'is-active': theme === 'dark' }]"
              @click="setTheme('dark')"
            >
              <SvgIcon name="moon" :size="16" />
              <span>深色</span>
            </button>
          </div>
        </div>
      </div>

      <div class="card info-card animate-slide-in-left" style="animation-delay: 150ms;">
        <div class="card-header">
          <SvgIcon name="lock" />
          <h3>账户安全</h3>
        </div>
        
        <div class="setting-item">
          <div class="setting-info">
            <span class="setting-label">登录密码</span>
            <span class="setting-desc">定期更换密码保护账户安全</span>
          </div>
          <el-button type="primary" size="small">修改密码</el-button>
        </div>

        <div class="setting-item">
          <div class="setting-info">
            <span class="setting-label">学号绑定</span>
            <span class="setting-desc">绑定学号以便身份验证</span>
          </div>
          <el-button v-if="!userStore.userInfo?.studentId" type="primary" size="small">
            绑定学号
          </el-button>
          <span v-else class="bound-text">
            <SvgIcon name="check" />
            已绑定
          </span>
        </div>
      </div>

      <div class="card logout-card animate-slide-in-left" style="animation-delay: 200ms;">
        <el-button type="danger" size="large" class="logout-btn" @click="handleLogout">
          <SvgIcon name="switch-button" />
          退出登录
        </el-button>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.profile-page {
  max-width: 600px;
}

.page-header {
  margin-bottom: var(--spacing-xl);

  h1 {
    font-family: var(--font-family-code);
    font-size: var(--font-size-2xl);
    margin-bottom: var(--spacing-xs);
  }

  p {
    color: var(--color-muted);
  }
}

.page-content {
  display: grid;
  gap: var(--spacing-lg);
}

.card {
  padding: var(--spacing-lg);
}

.card-header {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  margin-bottom: var(--spacing-lg);
  padding-bottom: var(--spacing-md);
  border-bottom: 1px solid var(--color-border);

  .el-icon {
    font-size: 20px;
    color: var(--color-primary);
  }

  h3 {
    font-family: var(--font-family-code);
    font-size: var(--font-size-lg);
  }
}

.setting-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--spacing-md) 0;
  border-bottom: 1px solid var(--color-border);

  &:last-child {
    border-bottom: none;
  }

  .setting-info {
    display: flex;
    flex-direction: column;
    gap: 2px;

    .setting-label {
      font-weight: 500;
    }

    .setting-desc {
      font-size: var(--font-size-xs);
      color: var(--color-muted);
    }
  }
}

.bound-text {
  display: flex;
  align-items: center;
  gap: 4px;
  color: var(--color-success);
  font-weight: 500;
}

.logout-card {
  margin-top: var(--spacing-md);
  
  .logout-btn {
    width: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: var(--spacing-xs);
    height: 48px;
    font-size: var(--font-size-base);
    font-weight: 600;
  }
}
</style>
