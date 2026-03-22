import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { Order, CreateOrderParams, OrderQueryParams } from '@/types/order'
import { 
  createOrder as createOrderApi, 
  getOrderList as getOrderListApi, 
  getOrderDetail as getOrderDetailApi,
  renewOrder as renewOrderApi,
  cancelOrder as cancelOrderApi,
  updateOrderStatus as updateOrderStatusApi
} from '@/api/order'

export const useOrderStore = defineStore('order', () => {
  const orderList = ref<Order[]>([])
  const currentOrder = ref<Order | null>(null)
  const loading = ref(false)
  const orderParams = ref<CreateOrderParams>({
    gridId: 0,
    size: '',
    duration: 30
  })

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

  async function createOrderAction(params: CreateOrderParams) {
    loading.value = true
    try {
      const res = await createOrderApi(params)
      currentOrder.value = res.data.order
      return res.data.order
    } finally {
      loading.value = false
    }
  }

  async function fetchOrderList(params?: OrderQueryParams) {
    loading.value = true
    try {
      const res = await getOrderListApi(params)
      orderList.value = res.data.list
    } finally {
      loading.value = false
    }
  }

  async function fetchOrderDetail(orderId: number) {
    loading.value = true
    try {
      const res = await getOrderDetailApi(orderId)
      currentOrder.value = res.data.order
    } finally {
      loading.value = false
    }
  }

  async function renewOrderAction(orderId: number, duration: number) {
    loading.value = true
    try {
      await renewOrderApi({ orderId, duration })
      await fetchOrderList()
    } finally {
      loading.value = false
    }
  }

  async function cancelOrderAction(orderId: number) {
    loading.value = true
    try {
      await cancelOrderApi({ orderId })
      await fetchOrderList()
    } finally {
      loading.value = false
    }
  }

  async function payOrderAction(orderId: number) {
    loading.value = true
    try {
      await updateOrderStatusApi(orderId, 1)
      await fetchOrderList()
    } finally {
      loading.value = false
    }
  }

  function setOrderParams(params: Partial<CreateOrderParams>) {
    orderParams.value = { ...orderParams.value, ...params }
  }

  return {
    orderList,
    currentOrder,
    loading,
    orderParams,
    activeOrders,
    pendingOrders,
    orderHistory,
    createOrderAction,
    fetchOrderList,
    fetchOrderDetail,
    renewOrderAction,
    cancelOrderAction,
    payOrderAction,
    setOrderParams
  }
})
