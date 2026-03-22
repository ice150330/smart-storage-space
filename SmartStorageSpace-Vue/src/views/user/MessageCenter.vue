<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useMessageStore } from '@/stores'
import { ElMessage, ElMessageBox } from 'element-plus'
import SvgIcon from '@/components/icons/SvgIcon.vue'

const messageStore = useMessageStore()
const loading = ref(false)

const messageList = computed(() => messageStore.messageList)

onMounted(async () => {
  loading.value = true
  await messageStore.fetchMessageList()
  loading.value = false
})

async function handleMarkRead(id: number) {
  await messageStore.markRead(id)
  ElMessage.success('已标记为已读')
}

async function handleMarkAllRead() {
  await messageStore.markAllRead()
  ElMessage.success('已全部标记为已读')
}

async function handleDelete(id: number) {
  await ElMessageBox.confirm('确定要删除这条消息吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
  await messageStore.deleteMessageAction(id)
  ElMessage.success('删除成功')
}

function getMessageTypeClass(type: string) {
  switch (type) {
    case '到期提醒': return 'type-warning'
    case '逾期提示': return 'type-danger'
    case '退款成功': return 'type-success'
    case '系统通知': return 'type-info'
    default: return 'type-default'
  }
}
</script>

<template>
  <div class="message-center-page">
    <div class="page-header animate-slide-in-left">
      <div class="header-left">
        <h1>消息中心</h1>
        <p>查看系统通知和提醒</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="handleMarkAllRead" class="mark-all-btn hover-lift-sm">
          <SvgIcon name="check" :size="16" />
          全部已读
        </el-button>
      </div>
    </div>

    <div v-loading="loading" class="page-content">
      <div v-if="messageList.length > 0" class="message-list">
        <div
          v-for="(message, index) in messageList"
          :key="message.id"
          :class="['card', 'message-card', { 'is-read': message.readStatus }]"
          :style="{ '--item-index': index }"
        >
          <div class="message-header">
            <div :class="['message-icon-wrapper', getMessageTypeClass(message.messageType)]">
              <SvgIcon name="bell" :size="20" class="message-icon" />
            </div>
            <div class="message-info">
              <h4 class="title">{{ message.title }}</h4>
              <span :class="['type-badge', getMessageTypeClass(message.messageType)]">
                {{ message.messageType }}
              </span>
            </div>
            <span class="send-time">{{ message.sendTime }}</span>
          </div>
          <p class="message-content">{{ message.content }}</p>
          <div class="message-actions">
            <el-button
              v-if="!message.readStatus"
              type="primary"
              link
              size="small"
              @click="handleMarkRead(message.id)"
            >
              标记已读
            </el-button>
            <el-button
              type="danger"
              link
              size="small"
              @click="handleDelete(message.id)"
            >
              <SvgIcon name="delete" />
              删除
            </el-button>
          </div>
        </div>
      </div>

      <div v-else class="empty-state animate-scale-in">
        <div class="empty-icon-wrapper">
          <SvgIcon name="bell" :size="64" class="empty-icon" />
        </div>
        <p class="empty-title">暂无消息</p>
        <p class="empty-description">您还没有任何消息</p>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.message-center-page {
  max-width: 800px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: var(--spacing-xl);
  gap: var(--spacing-md);
  flex-wrap: wrap;

  .header-left {
    h1 {
      font-family: var(--font-family-code);
      font-size: var(--font-size-2xl);
      margin-bottom: var(--spacing-xs);
    }

    p {
      color: var(--color-muted);
    }
  }

  .header-actions {
    .mark-all-btn {
      display: flex;
      align-items: center;
      gap: var(--spacing-xs);
      font-weight: 500;
      
      .dark & {
        background: var(--color-primary);
        border-color: var(--color-primary);
        
        &:hover {
          background: #3B82F6;
          border-color: #3B82F6;
        }
      }
    }
  }
}

.message-list {
  display: grid;
  gap: var(--spacing-md);
}

.message-card {
  padding: var(--spacing-lg);
  transition: all 0.25s ease;
  animation: fadeInUp 0.4s ease-out both;
  animation-delay: calc(var(--item-index) * 50ms);

  &:hover {
    transform: translateY(-2px);
    box-shadow: var(--shadow-lg);
  }

  &.is-read {
    opacity: 0.6;

    .message-icon {
      color: var(--color-muted);
    }
  }

  .dark & {
    background: var(--color-card);
    border-color: var(--color-border);
  }
}

.message-header {
  display: flex;
  align-items: flex-start;
  gap: var(--spacing-md);
  margin-bottom: var(--spacing-md);

  .message-icon-wrapper {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 40px;
    height: 40px;
    border-radius: var(--border-radius-md);
    flex-shrink: 0;

    &.type-warning {
      background: rgba(245, 158, 11, 0.15);
      color: #D97706;
    }
    &.type-danger {
      background: rgba(239, 68, 68, 0.15);
      color: #DC2626;
    }
    &.type-success {
      background: rgba(16, 185, 129, 0.15);
      color: #059669;
    }
    &.type-info, &.type-default {
      background: rgba(59, 130, 246, 0.15);
      color: #2563EB;
    }

    .dark & {
      &.type-warning {
        background: rgba(245, 158, 11, 0.2);
        color: #FBBF24;
      }
      &.type-danger {
        background: rgba(239, 68, 68, 0.2);
        color: #F87171;
      }
      &.type-success {
        background: rgba(16, 185, 129, 0.2);
        color: #34D399;
      }
      &.type-info, &.type-default {
        background: rgba(59, 130, 246, 0.2);
        color: #60A5FA;
      }
    }
  }

  .message-info {
    flex: 1;

    .title {
      font-size: var(--font-size-base);
      font-weight: 600;
      margin-bottom: var(--spacing-xs);
    }
  }

  .type-badge {
    font-size: var(--font-size-xs);
    padding: 2px 8px;
    border-radius: 4px;

    &.type-warning {
      background-color: rgba(245, 158, 11, 0.15);
      color: #D97706;
    }

    &.type-danger {
      background-color: rgba(239, 68, 68, 0.15);
      color: #DC2626;
    }

    &.type-success {
      background-color: rgba(16, 185, 129, 0.15);
      color: #059669;
    }

    &.type-info, &.type-default {
      background-color: rgba(59, 130, 246, 0.15);
      color: #2563EB;
    }

    .dark & {
      &.type-warning {
        background-color: rgba(245, 158, 11, 0.2);
        color: #FBBF24;
      }
      &.type-danger {
        background-color: rgba(239, 68, 68, 0.2);
        color: #F87171;
      }
      &.type-success {
        background-color: rgba(16, 185, 129, 0.2);
        color: #34D399;
      }
      &.type-info, &.type-default {
        background-color: rgba(59, 130, 246, 0.2);
        color: #60A5FA;
      }
    }
  }

  .send-time {
    font-size: var(--font-size-xs);
    color: var(--color-muted);
    white-space: nowrap;
  }
}

.message-content {
  color: var(--color-muted);
  font-size: var(--font-size-sm);
  line-height: 1.6;
  margin-bottom: var(--spacing-md);
}

.message-actions {
  display: flex;
  gap: var(--spacing-sm);
}

.empty-state {
  text-align: center;
  padding: var(--spacing-3xl) var(--spacing-lg);

  .empty-icon-wrapper {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    width: 120px;
    height: 120px;
    background: var(--color-primary);
    border-radius: 50%;
    margin-bottom: var(--spacing-lg);
  }

  .empty-icon {
    color: white;
  }

  .empty-title {
    font-size: var(--font-size-lg);
    font-weight: 600;
    margin-bottom: var(--spacing-xs);
  }

  .empty-description {
    color: var(--color-muted);
    margin-bottom: var(--spacing-lg);
  }
}
</style>
