<template>
  <div class="order-detail">
    <div class="page-header">
      <h2>订单详情</h2>
      <a-button @click="$router.back()">返回</a-button>
    </div>
    
    <a-spin :spinning="loading">
      <a-card v-if="order" class="order-info-card">
        <a-descriptions title="订单信息" bordered :column="2">
          <a-descriptions-item label="订单编号">{{ order.orderNo }}</a-descriptions-item>
          <a-descriptions-item label="订单状态">
            <a-tag :color="getStatusColor(order.status)">{{ order.statusText }}</a-tag>
          </a-descriptions-item>
          <a-descriptions-item label="下单用户">{{ order.username }}</a-descriptions-item>
          <a-descriptions-item label="订单金额">
            <span style="color: #ff4d4f; font-size: 18px; font-weight: 600">
              ¥{{ order.totalAmount.toFixed(2) }}
            </span>
          </a-descriptions-item>
          <a-descriptions-item label="创建时间">{{ formatDate(order.createdAt) }}</a-descriptions-item>
          <a-descriptions-item label="支付时间">{{ formatDate(order.paymentTime) || '-' }}</a-descriptions-item>
        </a-descriptions>
        
        <a-divider />
        
        <h3>商品列表</h3>
        <a-table
          :columns="itemColumns"
          :data-source="order.items"
          :pagination="false"
          row-key="id"
        >
          <template #bodyCell="{ column, record }">
            <template v-if="column.key === 'productPrice'">
              ¥{{ record.productPrice.toFixed(2) }}
            </template>
            <template v-if="column.key === 'subtotal'">
              <span style="color: #ff4d4f">¥{{ record.subtotal.toFixed(2) }}</span>
            </template>
          </template>
        </a-table>
        
        <a-divider />
        
        <div class="order-actions">
          <a-space>
            <a-button
              v-if="order.status === 1"
              type="primary"
              @click="handlePay"
              :loading="actionLoading"
            >
              立即支付
            </a-button>
            <a-popconfirm
              v-if="order.status === 1"
              title="确定要取消此订单吗？"
              @confirm="handleCancel"
            >
              <a-button :loading="actionLoading">取消订单</a-button>
            </a-popconfirm>
            <a-button
              v-if="userStore.isAdmin && order.status === 2"
              type="primary"
              @click="handleComplete"
              :loading="actionLoading"
            >
              完成订单
            </a-button>
          </a-space>
        </div>
      </a-card>
    </a-spin>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { useUserStore } from '@/store/user'
import { getOrderById, payOrder, cancelOrder, completeOrder } from '@/services/order'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const actionLoading = ref(false)
const order = ref(null)

const itemColumns = [
  { title: '商品名称', dataIndex: 'productName', key: 'productName' },
  { title: '单价', key: 'productPrice', dataIndex: 'productPrice' },
  { title: '数量', dataIndex: 'quantity', key: 'quantity' },
  { title: '小计', key: 'subtotal', dataIndex: 'subtotal' }
]

function formatDate(date) {
  return date ? dayjs(date).format('YYYY-MM-DD HH:mm:ss') : null
}

function getStatusColor(status) {
  const colors = { 1: 'orange', 2: 'blue', 3: 'green', 4: 'default' }
  return colors[status] || 'default'
}

async function loadOrder() {
  loading.value = true
  try {
    const res = await getOrderById(route.params.id)
    order.value = res.data
  } catch (error) {
    console.error('Failed to load order:', error)
    message.error('加载订单失败')
  } finally {
    loading.value = false
  }
}

async function handlePay() {
  actionLoading.value = true
  try {
    await payOrder(order.value.id)
    message.success('支付成功')
    loadOrder()
  } catch (error) {
    console.error('Failed to pay order:', error)
  } finally {
    actionLoading.value = false
  }
}

async function handleCancel() {
  actionLoading.value = true
  try {
    await cancelOrder(order.value.id)
    message.success('订单已取消')
    loadOrder()
  } catch (error) {
    console.error('Failed to cancel order:', error)
  } finally {
    actionLoading.value = false
  }
}

async function handleComplete() {
  actionLoading.value = true
  try {
    await completeOrder(order.value.id)
    message.success('订单已完成')
    loadOrder()
  } catch (error) {
    console.error('Failed to complete order:', error)
  } finally {
    actionLoading.value = false
  }
}

onMounted(() => {
  loadOrder()
})
</script>

<style scoped>
.order-detail {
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

.order-info-card {
  border-radius: 8px;
}

h3 {
  margin: 0 0 16px;
  font-size: 16px;
  font-weight: 600;
}

.order-actions {
  text-align: right;
}
</style>
