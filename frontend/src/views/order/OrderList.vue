<template>
  <div class="order-list">
    <div class="page-header">
      <h2>订单管理</h2>
    </div>
    
    <!-- Filter -->
    <a-card class="search-card">
      <a-form layout="inline">
        <a-form-item label="订单状态">
          <a-select
            v-model:value="statusFilter"
            placeholder="选择状态"
            allow-clear
            style="width: 150px"
            @change="handleFilterChange"
          >
            <a-select-option :value="1">待支付</a-select-option>
            <a-select-option :value="2">已支付</a-select-option>
            <a-select-option :value="3">已完成</a-select-option>
            <a-select-option :value="4">已取消</a-select-option>
          </a-select>
        </a-form-item>
      </a-form>
    </a-card>
    
    <a-table
      :columns="columns"
      :data-source="orders"
      :loading="loading"
      :pagination="pagination"
      @change="handleTableChange"
      row-key="id"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'orderNo'">
          <a @click="$router.push(`/orders/${record.id}`)">{{ record.orderNo }}</a>
        </template>
        
        <template v-if="column.key === 'totalAmount'">
          <span style="color: #ff4d4f; font-weight: 600">¥{{ record.totalAmount.toFixed(2) }}</span>
        </template>
        
        <template v-if="column.key === 'status'">
          <a-tag :color="getStatusColor(record.status)">
            {{ record.statusText }}
          </a-tag>
        </template>
        
        <template v-if="column.key === 'createdAt'">
          {{ formatDate(record.createdAt) }}
        </template>
        
        <template v-if="column.key === 'action'">
          <a-space>
            <a-button type="link" size="small" @click="$router.push(`/orders/${record.id}`)">
              查看
            </a-button>
            <a-button
              v-if="record.status === 1"
              type="link"
              size="small"
              @click="handlePay(record)"
            >
              支付
            </a-button>
            <a-popconfirm
              v-if="record.status === 1"
              title="确定要取消此订单吗？"
              @confirm="handleCancel(record.id)"
            >
              <a-button type="link" danger size="small">取消</a-button>
            </a-popconfirm>
            <a-button
              v-if="userStore.isAdmin && record.status === 2"
              type="link"
              size="small"
              @click="handleComplete(record.id)"
            >
              完成
            </a-button>
          </a-space>
        </template>
      </template>
    </a-table>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { useUserStore } from '@/store/user'
import { getOrders, payOrder, cancelOrder, completeOrder } from '@/services/order'
import dayjs from 'dayjs'

const userStore = useUserStore()

const loading = ref(false)
const orders = ref([])
const statusFilter = ref(undefined)

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (total) => `共 ${total} 条`
})

const columns = [
  { title: '订单编号', key: 'orderNo', dataIndex: 'orderNo' },
  { title: '用户', dataIndex: 'username', key: 'username', hidden: !userStore.isAdmin },
  { title: '订单金额', key: 'totalAmount', dataIndex: 'totalAmount' },
  { title: '状态', key: 'status', dataIndex: 'status' },
  { title: '创建时间', key: 'createdAt', width: 180 },
  { title: '操作', key: 'action', width: 200, fixed: 'right' }
].filter(col => !col.hidden)

function formatDate(date) {
  return date ? dayjs(date).format('YYYY-MM-DD HH:mm') : '-'
}

function getStatusColor(status) {
  const colors = {
    1: 'orange',
    2: 'blue',
    3: 'green',
    4: 'default'
  }
  return colors[status] || 'default'
}

async function loadOrders() {
  loading.value = true
  try {
    const res = await getOrders({
      page: pagination.current - 1,
      size: pagination.pageSize,
      status: statusFilter.value
    })
    orders.value = res.data.content
    pagination.total = res.data.totalElements
  } catch (error) {
    console.error('Failed to load orders:', error)
  } finally {
    loading.value = false
  }
}

function handleTableChange(pag) {
  pagination.current = pag.current
  pagination.pageSize = pag.pageSize
  loadOrders()
}

function handleFilterChange() {
  pagination.current = 1
  loadOrders()
}

async function handlePay(order) {
  try {
    await payOrder(order.id)
    message.success('支付成功')
    loadOrders()
  } catch (error) {
    console.error('Failed to pay order:', error)
  }
}

async function handleCancel(id) {
  try {
    await cancelOrder(id)
    message.success('订单已取消')
    loadOrders()
  } catch (error) {
    console.error('Failed to cancel order:', error)
  }
}

async function handleComplete(id) {
  try {
    await completeOrder(id)
    message.success('订单已完成')
    loadOrders()
  } catch (error) {
    console.error('Failed to complete order:', error)
  }
}

onMounted(() => {
  loadOrders()
})
</script>

<style scoped>
.order-list {
  padding: 0;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.page-header h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
}

.search-card {
  margin-bottom: 16px;
  border-radius: 8px;
}
</style>
