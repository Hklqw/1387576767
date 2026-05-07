<template>
  <div class="messages-page">
    <a-card title="消息中心" :bordered="false">
      <a-spin :spinning="loading">
        <div v-if="conversations.length === 0" class="empty-tip">
          暂无消息记录
        </div>
        <div v-else class="conversation-list">
          <div
            v-for="conv in conversations"
            :key="conv.id"
            class="conversation-item"
            @click="openChat(conv)"
          >
            <div class="conv-avatar">
              <a-avatar :size="48">
                {{ (conv.isMine ? conv.receiverName : conv.senderName)?.charAt(0) }}
              </a-avatar>
            </div>
            <div class="conv-content">
              <div class="conv-name">{{ conv.isMine ? conv.receiverName : conv.senderName }}</div>
              <div class="conv-message">
                <template v-if="conv.messageType === 'ORDER'">
                  [订单消息] {{ conv.orderNo }}
                </template>
                <template v-else>
                  {{ conv.content }}
                </template>
              </div>
            </div>
            <div class="conv-time">{{ formatTime(conv.createdAt) }}</div>
          </div>
        </div>
      </a-spin>
    </a-card>

    <!-- 聊天弹窗 -->
    <a-modal
      v-model:open="chatVisible"
      :title="chatPartnerName"
      width="500px"
      :footer="null"
    >
      <div class="chat-container">
        <div class="chat-messages" ref="messagesRef">
          <div
            v-for="msg in chatMessages"
            :key="msg.id"
            class="message-item"
            :class="{ 'mine': msg.isMine }"
          >
            <div class="message-content">
              <template v-if="msg.messageType === 'TEXT'">
                {{ msg.content }}
              </template>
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
    </a-modal>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { message } from 'ant-design-vue'
import { getConversationList, getConversation, sendMessage } from '@/services/chat'

const loading = ref(false)
const conversations = ref([])

const chatVisible = ref(false)
const chatPartnerId = ref(null)
const chatPartnerName = ref('')
const chatMessages = ref([])
const inputText = ref('')
const sending = ref(false)
const messagesRef = ref(null)

const loadConversations = async () => {
  loading.value = true
  try {
    const res = await getConversationList()
    conversations.value = res.data || []
  } catch (e) {
    console.error('Failed to load conversations:', e)
  } finally {
    loading.value = false
  }
}

const openChat = async (conv) => {
  chatPartnerId.value = conv.isMine ? conv.receiverId : conv.senderId
  chatPartnerName.value = conv.isMine ? conv.receiverName : conv.senderName
  chatVisible.value = true
  await loadChatMessages()
}

const loadChatMessages = async () => {
  try {
    const res = await getConversation(chatPartnerId.value)
    chatMessages.value = res.data || []
    scrollToBottom()
  } catch (e) {
    console.error('Failed to load messages:', e)
  }
}

const sendTextMessage = async () => {
  if (!inputText.value.trim()) return
  
  sending.value = true
  try {
    await sendMessage({
      receiverId: chatPartnerId.value,
      content: inputText.value.trim(),
      messageType: 'TEXT'
    })
    inputText.value = ''
    await loadChatMessages()
  } catch (e) {
    message.error('发送失败')
  } finally {
    sending.value = false
  }
}

const scrollToBottom = () => {
  nextTick(() => {
    if (messagesRef.value) {
      messagesRef.value.scrollTop = messagesRef.value.scrollHeight
    }
  })
}

const formatTime = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const now = new Date()
  const isToday = date.toDateString() === now.toDateString()
  if (isToday) {
    return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  }
  return date.toLocaleDateString('zh-CN', { month: '2-digit', day: '2-digit' })
}

const getStatusColor = (status) => {
  const colors = { 0: 'orange', 1: 'blue', 2: 'cyan', 3: 'green', 4: 'red' }
  return colors[status] || 'default'
}

onMounted(() => {
  loadConversations()
})
</script>

<style scoped>
.messages-page {
  max-width: 800px;
  margin: 0 auto;
  padding: 24px;
}

.empty-tip {
  text-align: center;
  color: #999;
  padding: 48px;
}

.conversation-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.conversation-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: #fafafa;
  border-radius: 8px;
  cursor: pointer;
  transition: background 0.2s;
}

.conversation-item:hover {
  background: #f0f0f0;
}

.conv-content {
  flex: 1;
  min-width: 0;
}

.conv-name {
  font-weight: 600;
  margin-bottom: 4px;
}

.conv-message {
  color: #666;
  font-size: 13px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.conv-time {
  color: #999;
  font-size: 12px;
}

.chat-container {
  display: flex;
  flex-direction: column;
  height: 400px;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  background: #f5f5f5;
  border-radius: 8px;
  margin-bottom: 16px;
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
  min-width: 180px;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  gap: 8px;
}

.order-amount {
  font-size: 16px;
  font-weight: bold;
  color: #FF5000;
}

.message-item.mine .order-amount {
  color: white;
}

.chat-input {
  display: flex;
  gap: 8px;
}

.chat-input .ant-input {
  flex: 1;
}
</style>
