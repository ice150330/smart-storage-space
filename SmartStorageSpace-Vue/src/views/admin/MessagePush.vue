<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { sendMessage, getMessageStats, getMessageHistory } from '@/api/message'
import { ElMessage } from 'element-plus'
import SvgIcon from '@/components/icons/SvgIcon.vue'
import type { Message } from '@/types/message'
const loading = ref(false)
const statsLoading = ref(false)
const historyLoading = ref(false)
const currentMode = ref<'overview' | 'send'>('overview')
const typeFilter = ref('')

const stats = ref({
  total: 0,
  system: 0,
  expire: 0,
  overdue: 0
})

const messageList = ref<Message[]>([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

const form = reactive({
  userIds: [] as number[],
  type: '系统通知',
  title: '',
  content: ''
})

const messageTypes = [
  { label: '系统通知', value: '系统通知' },
  { label: '到期提醒', value: '到期提醒' },
  { label: '逾期提示', value: '逾期提示' }
]

const typeOptions = [
  { label: '全部', value: '' },
  { label: '系统通知', value: '系统通知' },
  { label: '到期提醒', value: '到期提醒' },
  { label: '逾期提示', value: '逾期提示' }
]

async function fetchStats() {
  statsLoading.value = true
  try {
    const res = await getMessageStats()
    stats.value = res.data
  } catch {
    stats.value = { total: 0, system: 0, expire: 0, overdue: 0 }
  } finally {
    statsLoading.value = false
  }
}

async function fetchMessageList() {
  historyLoading.value = true
  try {
    const res = await getMessageHistory({
      type: typeFilter.value || undefined,
      page: currentPage.value,
      pageSize: pageSize.value
    })
    messageList.value = res.data.list || []
    total.value = res.data.total || 0
  } catch {
    messageList.value = []
    total.value = 0
  } finally {
    historyLoading.value = false
  }
}

function handleModeChange(mode: 'overview' | 'send') {
  currentMode.value = mode
  if (mode === 'overview') {
    fetchStats()
    fetchMessageList()
  }
}

function handleTypeChange(type: string) {
  typeFilter.value = type
  currentPage.value = 1
  fetchMessageList()
}

const totalPages = computed(() => Math.ceil(total.value / pageSize.value))

onMounted(() => {
  if (currentMode.value === 'overview') {
    fetchStats()
    fetchMessageList()
  }
})

async function handleSend() {
  if (!form.title || !form.content) {
    ElMessage.warning('请填写完整信息')
    return
  }

  loading.value = true
  try {
    await sendMessage({
      userIds: form.userIds.length > 0 ? form.userIds : undefined,
      type: form.type,
      title: form.title,
      content: form.content
    })
    ElMessage.success('发送成功')
    form.title = ''
    form.content = ''
    fetchStats()
  } catch (e) {
  } finally {
    loading.value = false
  }
}

function getMessageTypeClass(type: string) {
  switch (type) {
    case '系统通知': return 'type-system'
    case '到期提醒': return 'type-expire'
    case '逾期提示': return 'type-overdue'
    default: return 'type-default'
  }
}

function formatTime(time: string) {
  if (!time) return '-'
  return time.replace('T', ' ').substring(0, 19)
}
</script>

<template>
  <div class="message-push-page">
    <div class="admin-page-header animate-slide-in-left">
      <div class="header-left">
        <h1>消息推送</h1>
        <p>向用户发送系统消息和通知</p>
      </div>
    </div>

    <div class="mode-switch animate-fade-in">
      <div class="admin-capsule-group">
        <button
          :class="['admin-capsule-btn', { 'is-active': currentMode === 'overview' }]"
          @click="handleModeChange('overview')"
        >
          <SvgIcon name="list" :size="16" />
          总览消息
        </button>
        <button
          :class="['admin-capsule-btn', { 'is-active': currentMode === 'send' }]"
          @click="handleModeChange('send')"
        >
          <SvgIcon name="promotion" :size="16" />
          发送消息
        </button>
      </div>
    </div>

    <!-- 总览消息模式 -->
    <template v-if="currentMode === 'overview'">
      <div class="admin-stats-grid animate-fade-in-up">
        <div class="admin-stat-card">
          <div class="admin-stat-icon primary">
            <SvgIcon name="bell" :size="20" />
          </div>
          <div class="admin-stat-content">
            <span class="admin-stat-value primary">{{ stats.total }}</span>
            <span class="admin-stat-label">总发送</span>
          </div>
        </div>
        <div class="admin-stat-card">
          <div class="admin-stat-icon success">
            <SvgIcon name="check" :size="20" />
          </div>
          <div class="admin-stat-content">
            <span class="admin-stat-value success">{{ stats.system }}</span>
            <span class="admin-stat-label">系统通知</span>
          </div>
        </div>
        <div class="admin-stat-card">
          <div class="admin-stat-icon warning">
            <SvgIcon name="clock" :size="20" />
          </div>
          <div class="admin-stat-content">
            <span class="admin-stat-value warning">{{ stats.expire }}</span>
            <span class="admin-stat-label">到期提醒</span>
          </div>
        </div>
        <div class="admin-stat-card">
          <div class="admin-stat-icon danger">
            <SvgIcon name="warning" :size="20" />
          </div>
          <div class="admin-stat-content">
            <span class="admin-stat-value danger">{{ stats.overdue }}</span>
            <span class="admin-stat-label">逾期提示</span>
          </div>
        </div>
      </div>

      <div class="admin-toolbar animate-fade-in">
        <div class="admin-capsule-group">
          <button
            v-for="item in typeOptions"
            :key="item.value"
            :class="['admin-capsule-btn', { 'is-active': typeFilter === item.value }]"
            @click="handleTypeChange(item.value)"
          >
            {{ item.label }}
          </button>
        </div>
      </div>

      <div v-loading="historyLoading" class="admin-table-card animate-fade-in-up" style="animation-delay: 100ms;">
        <div v-if="messageList.length > 0" class="message-list">
          <div
            v-for="(msg, index) in messageList"
            :key="msg.id"
            class="message-item"
            :style="{ '--item-index': index }"
          >
            <div class="message-icon" :class="getMessageTypeClass(msg.messageType)">
              <SvgIcon name="bell" :size="20" />
            </div>
            <div class="message-content">
              <div class="message-header">
                <span class="message-title">{{ msg.title }}</span>
                <span :class="['admin-status-tag', getMessageTypeClass(msg.messageType)]">{{ msg.messageType }}</span>
              </div>
              <div class="message-text">{{ msg.content }}</div>
              <div class="message-time">{{ formatTime(msg.sendTime) }}</div>
            </div>
          </div>
        </div>
        <div v-else class="admin-empty-state">
          <SvgIcon name="bell" :size="48" />
          <p class="empty-title">暂无消息记录</p>
        </div>

        <div v-if="total > pageSize" class="pagination-wrapper">
          <div class="admin-capsule-group">
            <button
              class="admin-capsule-btn"
              :disabled="currentPage === 1"
              @click="currentPage--; fetchMessageList()"
            >
              上一页
            </button>
            <button
              v-for="page in totalPages"
              :key="page"
              :class="['admin-capsule-btn', { 'is-active': currentPage === page }]"
              @click="currentPage = page; fetchMessageList()"
            >
              {{ page }}
            </button>
            <button
              class="admin-capsule-btn"
              :disabled="currentPage === totalPages"
              @click="currentPage++; fetchMessageList()"
            >
              下一页
            </button>
          </div>
        </div>
      </div>
    </template>

    <!-- 发送消息模式 -->
    <template v-if="currentMode === 'send'">
      <div class="push-card animate-fade-in-up">
        <el-form :model="form" label-width="80px" class="push-form">
          <el-form-item label="消息类型">
            <div class="type-capsules">
              <div class="capsule-buttons">
                <button
                  v-for="item in messageTypes"
                  :key="item.value"
                  type="button"
                  :class="['type-btn', { 'is-active': form.type === item.value }]"
                  @click="form.type = item.value"
                >
                  {{ item.label }}
                </button>
              </div>
            </div>
          </el-form-item>

          <el-form-item label="消息标题">
            <el-input v-model="form.title" placeholder="请输入消息标题" class="form-input" />
          </el-form-item>

          <el-form-item label="消息内容">
            <el-input
              v-model="form.content"
              type="textarea"
              :rows="5"
              placeholder="请输入消息内容"
              class="form-textarea"
            />
          </el-form-item>

          <div class="form-actions">
            <el-button type="primary" :loading="loading" @click="handleSend" class="submit-btn">
              <SvgIcon v-if="!loading" name="promotion" :size="16" />
              {{ loading ? '发送中...' : '发送消息' }}
            </el-button>
          </div>
        </el-form>
      </div>
    </template>
  </div>
</template>

<style scoped lang="scss">
.message-push-page {
  .mode-switch {
    margin-bottom: var(--spacing-lg);

    .admin-capsule-group {
      display: inline-flex;
    }
  }

  .message-list {
    display: flex;
    flex-direction: column;
    gap: var(--spacing-md);
  }

  .message-item {
    display: flex;
    gap: var(--spacing-md);
    padding: var(--spacing-md);
    border-radius: var(--border-radius-md);
    transition: background 0.2s ease;

    &:hover {
      background: rgba(37, 99, 235, 0.05);
    }

    .message-icon {
      display: flex;
      align-items: center;
      justify-content: center;
      width: 40px;
      height: 40px;
      border-radius: 50%;
      flex-shrink: 0;

      &.type-system {
        background: rgba(16, 185, 129, 0.15);
        color: var(--color-success);
      }
      &.type-expire {
        background: rgba(245, 158, 11, 0.15);
        color: var(--color-warning);
      }
      &.type-overdue {
        background: rgba(239, 68, 68, 0.15);
        color: var(--color-danger);
      }
      &.type-default {
        background: rgba(37, 99, 235, 0.15);
        color: var(--color-primary);
      }
    }

    .message-content {
      flex: 1;
      min-width: 0;

      .message-header {
        display: flex;
        align-items: center;
        gap: var(--spacing-sm);
        margin-bottom: 4px;

        .message-title {
          font-weight: 600;
          color: var(--color-text);
        }
      }

      .message-text {
        font-size: var(--font-size-sm);
        color: var(--color-muted);
        margin-bottom: 4px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }

      .message-time {
        font-size: 12px;
        color: var(--color-muted);
      }
    }
  }

  .pagination-wrapper {
    display: flex;
    justify-content: center;
    margin-top: var(--spacing-lg);
  }

  .push-card {
    background: var(--color-card);
    border: 1px solid var(--color-border);
    border-radius: var(--border-radius-lg);
    padding: var(--spacing-xl);
  }

  .push-form {
    :deep(.el-form-item) {
      margin-bottom: var(--spacing-lg);
    }

    :deep(.el-form-item__label) {
      font-weight: 500;
      color: var(--color-text);
    }

    :deep(.el-input__wrapper) {
      border-radius: var(--border-radius-md);
      background: var(--color-card);
      border: 1px solid var(--color-border);
      box-shadow: none;
      transition: all 0.2s ease;
      
      &:hover {
        border-color: var(--color-primary-light);
      }
      
      &.is-focus {
        border-color: var(--color-primary);
        box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
      }
    }

    :deep(.el-textarea__inner) {
      border-radius: var(--border-radius-md);
      background: var(--color-card);
      border: 1px solid var(--color-border);
      box-shadow: none;
      transition: all 0.2s ease;
      resize: none;
      
      &:hover {
        border-color: var(--color-primary-light);
      }
      
      &:focus {
        border-color: var(--color-primary);
        box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
      }
    }

    :deep(.el-input__inner),
    :deep(.el-textarea__inner) {
      color: var(--color-text);
      
      &::placeholder {
        color: var(--color-muted);
      }
    }

    .type-capsules {
      display: flex;
      align-items: center;

      .type-btn {
        padding: 6px 16px;
        border: none;
        background: transparent;
        border-radius: 20px;
        font-size: var(--font-size-sm);
        color: var(--color-muted);
        cursor: pointer;
        transition: all 0.2s ease;
        white-space: nowrap;

        &:hover {
          color: var(--color-primary);
        }

        &.is-active {
          background: var(--color-primary);
          color: white;
        }
      }
    }

    .form-actions {
      display: flex;
      justify-content: flex-end;
      margin-top: var(--spacing-xl);
    }
  }

  .submit-btn {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 6px;
    min-width: 140px;
    height: 44px;
    padding: 0 32px;
    font-weight: 600;
    font-size: var(--font-size-base);
    border-radius: var(--border-radius-md);
    transition: all 0.3s ease;
    background: var(--color-primary);
    border: none;
    color: white;

    &:hover {
      background: var(--color-primary);
      opacity: 0.85;
    }

    &:active {
      opacity: 0.95;
    }
  }
}
</style>
