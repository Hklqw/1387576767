<template>
  <div class="chat-widget">
    <!-- 触发按钮 -->
    <div v-if="!isOpen" class="chat-trigger" @click="openChat">
      <CustomerServiceOutlined />
      <span>联系客服</span>
    </div>

    <!-- 聊天窗口 -->
    <div v-if="isOpen" class="chat-window">
      <div class="chat-header">
        <span>{{ sellerName || '客服' }}</span>
        <CloseOutlined class="close-btn" @click="closeChat" />
      </div>

      <div class="chat-messages" ref="messagesContainer">
        <div v-if="loading" class="loading-tip">加载中...</div>
        <div v-else-if="messages.length === 0" class="empty-tip">暂无消息，发送第一条消息吧</div>
        <div
          v-for="msg in messages"
          :key="msg.id"
          class="message-item"
          :class="{ 'mine': msg.isMine }"
        >
          <div class="message-content">
            <!-- 文本消息 -->
            <template v-if="msg.messageType === 'TEXT'">
              {{ msg.content }}
            </template>
            <!-- 订单消息 -->
            <template v-else-if="msg.messageType === 'ORDER'">
              <div class="order-card">
                <div class="order-header">
                  <span>订单号: {{ msg.orderNo }}</span>
                  <a-tag :color="getStatusColor(msg.orderStatus)">
                    {{ msg.orderStatusText }}
                  </a-tag>
                </div>
                <div class="order-amount">¥{{ msg.orderAmount }}</div>
              </div>
            </template>
          </div>
          <div class="message-time">{{ formatTime(msg.createdAt) }}</div>
        </div>
      </div>

      <div class="chat-input">
        <div class="input-actions">
          <a-button size="small" @click="showOrderPicker = true">
            <FileTextOutlined /> 发送订单
          </a-button>
        </div>
        <div class="input-row">
          <a-input
            v-model:value="inputText"
            placeholder="输入消息..."
            @pressEnter="sendTextMessage"
          />
          <a-button type="primary" @click="sendTextMessage" :loading="sending">
            发送
          </a-button>
        </div>
      </div>
    </div>

    <!-- 订单选择弹窗 -->
    <a-modal
      v-model:open="showOrderPicker"
      title="选择订单发送"
      :footer="null"
      width="500px"
    >
      <div v-if="ordersLoading" style="text-align: center; padding: 20px;">加载中...</div>
      <div v-else-if="orders.length === 0" style="text-align: center; padding: 20px;">暂无订单</div>
      <div v-else class="order-list">
        <div
          v-for="order in orders"
          :key="order.id"
          class="order-item"
          @click="sendOrderMessage(order)"
        >
          <div class="order-info">
            <span>{{ order.orderNo }}</span>
            <a-tag :color="getStatusColor(order.status)">{{ order.statusText }}</a-tag>
          </div>
          <div class="order-amount">¥{{ order.totalAmount }}</div>
        </div>
      </div>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, watch, nextTick, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { CustomerServiceOutlined, CloseOutlined, FileTextOutlined } from '@ant-design/icons-vue'
import { sendMessage, getConversation } from '@/services/chat'
import { getOrders } from '@/services/order'

const props = defineProps({
  sellerId: { type: Number, required: true },
  sellerName: { type: String, default: '客服' }
})

const isOpen = ref(false)
const loading = ref(false)
const sending = ref(false)
const messages = ref([])
const inputText = ref('')
const messagesContainer = ref(null)

const showOrderPicker = ref(false)
const ordersLoading = ref(false)
const orders = ref([])

let refreshInterval = null

const openChat = async () => {
  isOpen.value = true
  await loadMessages()
  startRefresh()
}

const closeChat = () => {
  isOpen.value = false
  stopRefresh()
}

const loadMessages = async () => {
  loading.value = true
  try {
    const res = await getConversation(props.sellerId)
    messages.value = res.data || []
    scrollToBottom()
  } catch (e) {
    console.error('Failed to load messages:', e)
  } finally {
    loading.value = false
  }
}

const sendTextMessage = async () => {
  if (!inputText.value.trim()) return
  
  sending.value = true
  try {
    await sendMessage({
      receiverId: props.sellerId,
      content: inputText.value.trim(),
      messageType: 'TEXT'
    })
    inputText.value = ''
    await loadMessages()
  } catch (e) {
    message.error('发送失败')
  } finally {
    sending.value = false
  }
}

const sendOrderMessage = async (order) => {
  sending.value = true
  try {
    await sendMessage({
      receiverId: props.sellerId,
      messageType: 'ORDER',
      orderId: order.id
    })
    showOrderPicker.value = false
    await loadMessages()
    message.success('订单已发送')
  } catch (e) {
    message.error('发送失败')
  } finally {
    sending.value = false
  }
}

const loadOrders = async () => {
  ordersLoading.value = true
  try {
    const res = await getOrders({ page: 0, size: 20 })
    orders.value = res.data?.content || []
  } catch (e) {
    console.error('Failed to load orders:', e)
  } finally {
    ordersLoading.value = false
  }
}

watch(showOrderPicker, (val) => {
  if (val) loadOrders()
})

const scrollToBottom = () => {
  nextTick(() => {
    if (messagesContainer.value) {
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
    }
  })
}

const startRefresh = () => {
  refreshInterval = setInterval(loadMessages, 5000) // 每5秒刷新
}

const stopRefresh = () => {
  if (refreshInterval) {
    clearInterval(refreshInterval)
    refreshInterval = null
  }
}

const formatTime = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

const getStatusColor = (status) => {
  const colors = { 0: 'orange', 1: 'blue', 2: 'cyan', 3: 'green', 4: 'red' }
  return colors[status] || 'default'
}
</script>

<style scoped>
.chat-widget {
  position: fixed;
  bottom: 100px;
  right: 30px;
  z-index: 1000;
}

.chat-trigger {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 20px;
  background: linear-gradient(135deg, #FF5000, #FF6B00);
  color: white;
  border-radius: 24px;
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(255, 80, 0, 0.3);
  transition: transform 0.2s;
}

.chat-trigger:hover {
  transform: scale(1.05);
}

.chat-window {
  width: 360px;
  height: 500px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  background: linear-gradient(135deg, #FF5000, #FF6B00);
  color: white;
  font-weight: 600;
}

.close-btn {
  cursor: pointer;
  font-size: 16px;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  background: #f5f5f5;
}

.loading-tip, .empty-tip {
  text-align: center;
  color: #999;
  padding: 20px;
}

.message-item {
  margin-bottom: 12px;
}

.message-item.mine {
  text-align: right;
}

.message-content {
  display: inline-block;
  max-width: 80%;
  padding: 10px 14px;
  background: white;
  border-radius: 12px;
  text-align: left;
}

.message-item.mine .message-content {
  background: #FF5000;
  color: white;
}

.message-time {
  font-size: 11px;
  color: #999;
  margin-top: 4px;
}

.order-card {
  min-width: 200px;
}

.order-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.order-amount {
  font-size: 18px;
  font-weight: bold;
  color: #FF5000;
}

.message-item.mine .order-amount {
  color: white;
}

.chat-input {
  padding: 12px;
  border-top: 1px solid #eee;
}

.input-actions {
  margin-bottom: 8px;
}

.input-row {
  display: flex;
  gap: 8px;
}

.input-row .ant-input {
  flex: 1;
}

.order-list {
  max-height: 300px;
  overflow-y: auto;
}

.order-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background 0.2s;
}

.order-item:hover {
  background: #f5f5f5;
}

.order-info {
  display: flex;
  gap: 8px;
  align-items: center;
}
</style>
