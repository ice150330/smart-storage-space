<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useAdminStore } from '@/stores'
import { createGrid, deleteGrid, updateGrid, updateGridStatus } from '@/api/storage'
import type { StorageGrid } from '@/types/storage'
import { ElMessage, ElMessageBox } from 'element-plus'
import AdminGridCard from '@/components/admin/AdminGridCard.vue'
import SvgIcon from '@/components/icons/SvgIcon.vue'

const adminStore = useAdminStore()
const loading = ref(false)

const statusFilter = ref('')
const showDialog = ref(false)
const dialogMode = ref<'add' | 'edit'>('add')
const editingGrid = ref<StorageGrid | null>(null)

const gridForm = ref<{
  gridNo: string
  size: '大' | '中' | '小'
  location: string
  rentPrice: number
}>({
  gridNo: '',
  size: '小',
  location: '',
  rentPrice: 0
})

const statusOptions = [
  { label: '全部状态', value: '' },
  { label: '空闲', value: '0' },
  { label: '占用', value: '1' },
  { label: '维护', value: '2' }
]

const sizeOptions = ['小', '中', '大']

const filteredGrids = computed(() => {
  if (!adminStore.allGridStatus) return []
  if (statusFilter.value === '') return adminStore.allGridStatus
  return adminStore.allGridStatus.filter(g => g.status === Number(statusFilter.value))
})

onMounted(async () => {
  await fetchData()
})

async function fetchData() {
  loading.value = true
  try {
    await adminStore.fetchAllGridStatus()
  } finally {
    loading.value = false
  }
}

function openAddDialog() {
  dialogMode.value = 'add'
  gridForm.value = {
    gridNo: '',
    size: '小',
    location: '',
    rentPrice: 0
  }
  editingGrid.value = null
  showDialog.value = true
}

function openEditDialog(grid: StorageGrid) {
  dialogMode.value = 'edit'
  editingGrid.value = grid
  gridForm.value = {
    gridNo: grid.gridNo,
    size: grid.size,
    location: grid.location,
    rentPrice: grid.rentPrice
  }
  showDialog.value = true
}

async function handleSubmit() {
  if (!gridForm.value.gridNo || !gridForm.value.location) {
    ElMessage.warning('请填写完整信息')
    return
  }

  try {
    if (dialogMode.value === 'add') {
      await createGrid(gridForm.value)
      ElMessage.success('添加成功')
    } else if (editingGrid.value) {
      await updateGrid(editingGrid.value.id, gridForm.value)
      ElMessage.success('更新成功')
    }
    showDialog.value = false
    await fetchData()
  } catch (e) {
    // error
  }
}

async function handleDelete(gridId: number) {
  try {
    await ElMessageBox.confirm('确定要删除这个格子吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteGrid(gridId)
    ElMessage.success('删除成功')
    await fetchData()
  } catch (e) {
    // cancelled
  }
}

async function handleStatusChange(grid: StorageGrid, status: number) {
  try {
    await updateGridStatus(grid.id, status)
    ElMessage.success('状态更新成功')
    await fetchData()
  } catch (e) {
    // error
  }
}
</script>

<template>
  <div class="grid-manage-page">
    <div class="admin-page-header animate-slide-in-left">
      <div class="header-left">
        <h1>格子管理</h1>
        <p>管理所有存储格子</p>
      </div>
    </div>

    <div class="toolbar animate-fade-in">
      <div class="admin-stats-grid">
        <div class="admin-stat-card">
          <div class="admin-stat-icon primary">
            <SvgIcon name="grid" :size="20" />
          </div>
          <div class="admin-stat-content">
            <span class="admin-stat-value primary">{{ filteredGrids.length }}</span>
            <span class="admin-stat-label">全部格子</span>
          </div>
        </div>
        <div class="admin-stat-card">
          <div class="admin-stat-icon success">
            <SvgIcon name="check" :size="20" />
          </div>
          <div class="admin-stat-content">
            <span class="admin-stat-value success">{{ filteredGrids.filter(g => g.status === 0).length }}</span>
            <span class="admin-stat-label">空闲</span>
          </div>
        </div>
        <div class="admin-stat-card">
          <div class="admin-stat-icon warning">
            <SvgIcon name="lock" :size="20" />
          </div>
          <div class="admin-stat-content">
            <span class="admin-stat-value warning">{{ filteredGrids.filter(g => g.status === 1).length }}</span>
            <span class="admin-stat-label">占用</span>
          </div>
        </div>
        <div class="admin-stat-card">
          <div class="admin-stat-icon danger">
            <SvgIcon name="warning" :size="20" />
          </div>
          <div class="admin-stat-content">
            <span class="admin-stat-value danger">{{ filteredGrids.filter(g => g.status === 2).length }}</span>
            <span class="admin-stat-label">维护</span>
          </div>
        </div>
      </div>
      <div class="filter-row">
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
          <button class="admin-action-btn" @click="openAddDialog">
            <SvgIcon name="plus" :size="16" />
            添加格子
          </button>
        </div>
      </div>
    </div>

    <div v-loading="loading" class="grid-list">
      <AdminGridCard
        v-for="(grid, index) in filteredGrids"
        :key="grid.id"
        :grid="grid"
        class="grid-item"
        :style="{ '--item-index': index }"
        @edit="openEditDialog"
        @delete="handleDelete"
        @status-change="handleStatusChange"
      />
    </div>

    <div v-if="filteredGrids.length === 0 && !loading" class="admin-empty-state animate-scale-in">
      <div class="empty-icon-wrapper">
        <SvgIcon name="grid" :size="64" />
      </div>
      <p class="empty-title">暂无格子</p>
      <p class="empty-description">点击"添加格子"创建新格子</p>
      <el-button type="primary" @click="openAddDialog">添加格子</el-button>
    </div>

    <el-dialog
      v-model="showDialog"
      :title="dialogMode === 'add' ? '添加格子' : '编辑格子'"
      width="500px"
    >
      <el-form :model="gridForm" label-width="80px">
        <el-form-item label="格子编号" required>
          <el-input v-model="gridForm.gridNo" placeholder="如 A-01" />
        </el-form-item>
        <el-form-item label="规格" required>
          <el-select v-model="gridForm.size" placeholder="选择规格">
            <el-option
              v-for="size in sizeOptions"
              :key="size"
              :label="size + '格'"
              :value="size"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="位置" required>
          <el-input v-model="gridForm.location" placeholder="如 一楼东区" />
        </el-form-item>
        <el-form-item label="日租金" required>
          <el-input-number v-model="gridForm.rentPrice" :min="0" :step="1" />
          <span class="unit">元/天</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">
          {{ dialogMode === 'add' ? '添加' : '保存' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
.grid-manage-page {
  .filter-row {
    display: flex;
    justify-content: space-between;
    align-items: center;
    flex-wrap: wrap;
    gap: var(--spacing-md);
  }
}

.grid-list {
  margin-top: var(--spacing-lg);
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: var(--spacing-md);
}

.grid-item {
  animation: fadeInUp 0.4s ease-out both;
  animation-delay: calc(var(--item-index) * 30ms);
}

.unit {
  margin-left: var(--spacing-sm);
  color: var(--color-muted);
}
</style>
