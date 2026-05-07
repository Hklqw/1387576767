<template>
  <div class="profile-page">
    <div class="profile-header">
      <a-avatar :size="80" style="background-color: #FF5000">
        {{ userStore.username?.charAt(0).toUpperCase() }}
      </a-avatar>
      <div class="profile-info">
        <h2>{{ userStore.username }}</h2>
        <p>{{ userStore.user?.email || '未设置邮箱' }}</p>
        <a-tag :color="userStore.isAdmin ? 'orange' : 'blue'">
          {{ userStore.isAdmin ? '管理员' : '普通用户' }}
        </a-tag>
      </div>
    </div>
    
    <div class="profile-content">
      <a-row :gutter="24">
        <a-col :xs="24" :lg="8">
          <a-card title="我的订单" class="profile-card" @click="$router.push('/orders')">
            <template #extra>
              <RightOutlined />
            </template>
            <div class="card-stat">
              <FileTextOutlined class="stat-icon" />
              <span>查看全部订单</span>
            </div>
          </a-card>
        </a-col>
        
        <a-col :xs="24" :lg="8">
          <a-card title="购物车" class="profile-card" @click="$router.push('/cart')">
            <template #extra>
              <RightOutlined />
            </template>
            <div class="card-stat">
              <ShoppingCartOutlined class="stat-icon" />
              <span>{{ cartStore.itemCount }} 件商品</span>
            </div>
          </a-card>
        </a-col>
        
        <a-col :xs="24" :lg="8" v-if="userStore.isAdmin">
          <a-card title="管理后台" class="profile-card" @click="$router.push('/admin')">
            <template #extra>
              <RightOutlined />
            </template>
            <div class="card-stat">
              <SettingOutlined class="stat-icon" />
              <span>进入管理中心</span>
            </div>
          </a-card>
        </a-col>
      </a-row>
      
      <a-card title="账户设置" class="settings-card">
        <a-form :model="formState" layout="vertical" @finish="handleUpdate">
          <a-row :gutter="24">
            <a-col :xs="24" :lg="12">
              <a-form-item label="用户名">
                <a-input :value="userStore.username" disabled />
              </a-form-item>
            </a-col>
            <a-col :xs="24" :lg="12">
              <a-form-item label="邮箱" name="email">
                <a-input v-model:value="formState.email" placeholder="请输入邮箱" />
              </a-form-item>
            </a-col>
            <a-col :xs="24" :lg="12">
              <a-form-item label="手机号" name="phone">
                <a-input v-model:value="formState.phone" placeholder="请输入手机号" />
              </a-form-item>
            </a-col>
            <a-col :xs="24" :lg="12">
              <a-form-item label="新密码" name="password">
                <a-input-password v-model:value="formState.password" placeholder="留空则不修改" />
              </a-form-item>
            </a-col>
          </a-row>
          <a-form-item>
            <a-space>
              <a-button type="primary" html-type="submit" :loading="loading">
                保存修改
              </a-button>
              <a-button danger @click="handleLogout">
                退出登录
              </a-button>
            </a-space>
          </a-form-item>
        </a-form>
      </a-card>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { useUserStore } from '@/store/user'
import { useCartStore } from '@/store/cart'
import {
  RightOutlined,
  FileTextOutlined,
  ShoppingCartOutlined,
  SettingOutlined
} from '@ant-design/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const loading = ref(false)
const formState = reactive({
  email: '',
  phone: '',
  password: ''
})

async function handleUpdate() {
  loading.value = true
  try {
    // TODO: Call API to update user profile
    message.success('保存成功')
  } catch (error) {
    console.error('Update failed:', error)
  } finally {
    loading.value = false
  }
}

function handleLogout() {
  userStore.logout()
  router.push('/login')
}

onMounted(() => {
  if (userStore.user) {
    formState.email = userStore.user.email || ''
    formState.phone = userStore.user.phone || ''
  }
  cartStore.fetchCart()
})
</script>

<style scoped>
.profile-page {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
}

.profile-header {
  display: flex;
  align-items: center;
  gap: 24px;
  padding-bottom: 24px;
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 24px;
}

.profile-info h2 {
  margin: 0 0 8px;
  font-size: 24px;
}

.profile-info p {
  color: #999;
  margin: 0 0 8px;
}

.profile-content {
  max-width: 900px;
}

.profile-card {
  cursor: pointer;
  transition: all 0.3s;
  margin-bottom: 24px;
}

.profile-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  border-color: #FF5000;
}

.card-stat {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 16px;
}

.stat-icon {
  font-size: 24px;
  color: #FF5000;
}

.settings-card {
  margin-top: 24px;
}
</style>
