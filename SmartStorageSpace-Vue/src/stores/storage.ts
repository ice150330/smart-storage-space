import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { StorageGrid, GridQueryParams, GridPrice } from '@/types/storage'
import { getGridList as getGridListApi, getGridPrices as getGridPricesApi, getMyGrid as getMyGridApi } from '@/api/storage'

export const useStorageStore = defineStore('storage', () => {
  const gridList = ref<StorageGrid[]>([])
  const selectedGrid = ref<StorageGrid | null>(null)
  const myGrid = ref<StorageGrid | null>(null)
  const gridPrices = ref<GridPrice[]>([])
  const loading = ref(false)
  const filters = ref<GridQueryParams>({
    page: 1,
    pageSize: 20
  })

  const availableGrids = computed(() => gridList.value.filter(g => g.status === 0))
  const occupiedGrids = computed(() => gridList.value.filter(g => g.status === 1))
  const maintenanceGrids = computed(() => gridList.value.filter(g => g.status === 2))

  async function fetchGridList(params?: GridQueryParams) {
    loading.value = true
    try {
      const res = await getGridListApi({ ...filters.value, ...params })
      gridList.value = res.data.list
    } finally {
      loading.value = false
    }
  }

  async function fetchGridPrices() {
    try {
      const res = await getGridPricesApi()
      gridPrices.value = res.data.prices
    } catch {
    }
  }

  async function fetchMyGrid() {
    try {
      const res = await getMyGridApi()
      myGrid.value = res.data.grid
    } catch {
      myGrid.value = null
    }
  }

  function selectGrid(grid: StorageGrid) {
    selectedGrid.value = grid
  }

  function clearSelection() {
    selectedGrid.value = null
  }

  function setFilters(newFilters: Partial<GridQueryParams>) {
    filters.value = { ...filters.value, ...newFilters }
  }

  return {
    gridList,
    selectedGrid,
    myGrid,
    gridPrices,
    loading,
    filters,
    availableGrids,
    occupiedGrids,
    maintenanceGrids,
    fetchGridList,
    fetchGridPrices,
    fetchMyGrid,
    selectGrid,
    clearSelection,
    setFilters
  }
})
