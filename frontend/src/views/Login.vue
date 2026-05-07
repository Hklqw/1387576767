<template>
  <div class="login-page">
    <div class="login-box">
      <div class="login-logo">
        <ShopOutlined class="logo-icon" />
        <div class="login-logo-text">淘乐购</div>
      </div>
      
      <div class="login-title">账号登录</div>
      
      <a-form
        :model="formState"
        :rules="rules"
        @finish="handleLogin"
        layout="vertical"
      >
        <a-form-item name="username">
          <a-input
            v-model:value="formState.username"
            size="large"
            placeholder="用户名"
          >
            <template #prefix>
              <UserOutlined style="color: #999" />
            </template>
          </a-input>
        </a-form-item>
        
        <a-form-item name="password">
          <a-input-password
            v-model:value="formState.password"
            size="large"
            placeholder="密码"
          >
            <template #prefix>
              <LockOutlined style="color: #999" />
            </template>
          </a-input-password>
        </a-form-item>
        
        <a-form-item>
          <a-button
            type="primary"
            html-type="submit"
            size="large"
            block
            :loading="loading"
            class="login-btn"
          >
            登录
          </a-button>
        </a-form-item>
        
        <div class="login-footer">
          <span>还没有账号？</span>
          <router-link to="/register">立即注册</router-link>
        </div>
      </a-form>
      
      <a-divider>测试账号</a-divider>
      <div class="test-accounts">
        <a-tag color="orange" @click="fillAdmin">管理员: admin / admin123</a-tag>
        <a-tag color="green" @click="fillUser">用户: user / user123</a-tag>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { message } from 'ant-design-vue'
import { useUserStore } from '@/store/user'
import { ShopOutlined, UserOutlined, LockOutlined } from '@ant-design/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const formState = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名' }],
  password: [{ required: true, message: '请输入密码' }]
}

function fillAdmin() {
  formState.username = 'admin'
  formState.password = 'admin123'
}

function fillUser() {
  formState.username = 'user'
  formState.password = 'user123'
}

async function handleLogin() {
  loading.value = true
  try {
    await userStore.login(formState)
    message.success('登录成功')
    
    const redirect = route.query.redirect || '/'
    router.push(redirect)
  } catch (error) {
    console.error('Login failed:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #FF5000 0%, #FF6600 50%, #FF8C00 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
}

.login-box {
  background: #fff;
  border-radius: 16px;
  padding: 48px;
  width: 420px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.2);
}

.login-logo {
  text-align: center;
  margin-bottom: 24px;
}

.logo-icon {
  font-size: 48px;
  color: #FF5000;
}

.login-logo-text {
  font-size: 28px;
  font-weight: bold;
  color: #FF5000;
  margin-top: 8px;
}

.login-title {
  text-align: center;
  font-size: 20px;
  color: #333;
  margin-bottom: 32px;
}

.login-btn {
  height: 48px;
  font-size: 16px;
  background: #FF5000;
  border-color: #FF5000;
}

.login-btn:hover {
  background: #FF6600;
  border-color: #FF6600;
}

.login-footer {
  text-align: center;
  color: #666;
}

.login-footer a {
  color: #FF5000;
  margin-left: 4px;
}

.test-accounts {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 8px;
}

.test-accounts .ant-tag {
  cursor: pointer;
  margin: 0;
}

.test-accounts .ant-tag:hover {
  opacity: 0.8;
}
</style>
