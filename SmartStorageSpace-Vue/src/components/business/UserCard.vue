<script setup lang="ts">
import type { User } from '@/types/user'
import SvgIcon from '@/components/icons/SvgIcon.vue'

interface Props {
  user: User
}

defineProps<Props>()
</script>

<template>
  <div class="user-card animate-scale-in">
    <div class="card-content">
      <div class="avatar-section">
        <div class="avatar-container">
          <el-avatar :size="72" class="user-avatar">
            <SvgIcon name="user" :size="36" />
          </el-avatar>
          <div class="role-icon" v-if="user.role === 1">
            <SvgIcon name="star" :size="14" />
          </div>
        </div>
      </div>

      <div class="info-section">
        <div class="name-row">
          <h3 class="name">{{ user.realName }}</h3>
          <span class="status-tag" :class="user.status === 1 ? 'active' : 'inactive'">
            {{ user.status === 1 ? '正常' : '禁用' }}
          </span>
        </div>
        <p class="username">@{{ user.username }}</p>

        <div class="info-grid">
          <div class="info-item">
            <SvgIcon class="icon" name="ticket" />
            <span class="label">学号</span>
            <span class="value">{{ user.studentId || '-' }}</span>
          </div>
          <div class="info-item">
            <SvgIcon class="icon" name="phone" />
            <span class="label">手机</span>
            <span class="value">{{ user.phone || '-' }}</span>
          </div>
          <div class="info-item">
            <SvgIcon class="icon" name="message" />
            <span class="label">邮箱</span>
            <span class="value">{{ user.email || '-' }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.user-card {
  background: var(--color-card);
  border: 1px solid var(--color-border);
  border-radius: var(--border-radius-lg);
  padding: var(--spacing-lg);
  transition: all 0.3s ease;

  &:hover {
    border-color: var(--color-primary);
    box-shadow: 0 4px 20px rgba(37, 99, 235, 0.15);
    transform: translateY(-2px);
  }
}

.card-content {
  display: flex;
  gap: var(--spacing-lg);
}

.avatar-section {
  flex-shrink: 0;
}

.avatar-container {
  position: relative;
  padding: 4px;
  background: linear-gradient(135deg, var(--color-primary), var(--color-accent));
  border-radius: 50%;

  .user-avatar {
    background: var(--color-primary-light);
    border: 3px solid var(--color-card);
    display: flex;
    align-items: center;
    justify-content: center;
  }

  .role-icon {
    position: absolute;
    bottom: 0;
    right: 0;
    width: 24px;
    height: 24px;
    background: linear-gradient(135deg, #f59e0b, #d97706);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    color: white;
    border: 2px solid var(--color-card);
  }
}

.info-section {
  flex: 1;
  min-width: 0;
}

.name-row {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  margin-bottom: 4px;

  .name {
    font-family: var(--font-family-code);
    font-size: var(--font-size-xl);
    font-weight: 600;
    color: var(--color-text);
    margin: 0;
  }

  .status-tag {
    padding: 2px 8px;
    border-radius: 12px;
    font-size: var(--font-size-xs);
    font-weight: 500;

    &.active {
      background: rgba(16, 185, 129, 0.15);
      color: var(--color-success);
    }

    &.inactive {
      background: rgba(239, 68, 68, 0.15);
      color: var(--color-danger);
    }
  }
}

.username {
  font-size: var(--font-size-sm);
  color: var(--color-muted);
  margin-bottom: var(--spacing-md);
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--spacing-sm);
}

.info-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  padding: var(--spacing-sm);
  background: var(--color-background);
  border-radius: var(--border-radius-md);
  transition: all 0.2s ease;

  &:hover {
    background: var(--color-primary);

    .icon {
      color: #fff;
    }

    .label {
      color: rgba(255, 255, 255, 0.8);
    }

    .value {
      color: #fff;
    }
  }

  .icon {
    font-size: 16px;
    color: var(--color-primary);
  }

  .label {
    font-size: var(--font-size-xs);
    color: var(--color-muted);
  }

  .value {
    font-size: var(--font-size-sm);
    font-weight: 500;
    color: var(--color-text);
    font-family: var(--font-family-code);
    max-width: 100%;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}
</style>
