<template>
  <div class="register-page">
    <div class="register-box">
      <div class="register-logo">
        <ShopOutlined class="logo-icon" />
        <div class="register-logo-text">淘乐购</div>
      </div>
      
      <div class="register-title">用户注册</div>
      
      <a-tabs v-model:activeKey="activeTab" centered class="register-tabs">
        <a-tab-pane key="USER" tab="个人注册" />
        <a-tab-pane key="MERCHANT" tab="商家注册" />
      </a-tabs>

      <a-form
        :model="formState"
        :rules="rules"
        @finish="handleRegister"
        layout="vertical"
        class="register-form"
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
        
        <a-form-item name="confirmPassword">
          <a-input-password
            v-model:value="formState.confirmPassword"
            size="large"
            placeholder="确认密码"
          >
            <template #prefix>
              <LockOutlined style="color: #999" />
            </template>
          </a-input-password>
        </a-form-item>
        
        <template v-if="activeTab === 'MERCHANT'">
          <a-form-item name="companyName" :rules="[{ required: true, message: '请输入公司名称' }]">
            <a-input
              v-model:value="formState.companyName"
              size="large"
              placeholder="公司名称"
            >
              <template #prefix>
                <BankOutlined style="color: #999" />
              </template>
            </a-input>
          </a-form-item>

          <a-form-item name="licenseCode" :rules="[{ required: true, message: '请输入营业执照号' }]">
            <a-input
              v-model:value="formState.licenseCode"
              size="large"
              placeholder="营业执照号"
            >
              <template #prefix>
                <IdcardOutlined style="color: #999" />
              </template>
            </a-input>
          </a-form-item>
        </template>

        <a-form-item name="email">
          <a-input
            v-model:value="formState.email"
            size="large"
            placeholder="邮箱（选填）"
          >
            <template #prefix>
              <MailOutlined style="color: #999" />
            </template>
          </a-input>
        </a-form-item>
        
        <a-form-item>
          <a-button
            type="primary"
            html-type="submit"
            size="large"
            block
            :loading="loading"
            class="register-btn"
          >
            注册
          </a-button>
        </a-form-item>
        
        <div class="register-footer">
          <span>已有账号？</span>
          <router-link to="/login">立即登录</router-link>
        </div>
      </a-form>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { register } from '@/services/auth'
import { 
  ShopOutlined, 
  UserOutlined, 
  LockOutlined, 
  MailOutlined,
  BankOutlined,
  IdcardOutlined
} from '@ant-design/icons-vue'

const router = useRouter()
const loading = ref(false)
const activeTab = ref('USER')

const formState = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  email: '',
  companyName: '',
  licenseCode: ''
})

const validateConfirmPassword = async (rule, value) => {
  if (value !== formState.password) {
    throw new Error('两次密码不一致')
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名' },
    { min: 3, max: 20, message: '用户名长度3-20个字符' }
  ],
  password: [
    { required: true, message: '请输入密码' },
    { min: 6, message: '密码至少6个字符' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码' },
    { validator: validateConfirmPassword }
  ],
  email: [
    { type: 'email', message: '请输入有效的邮箱地址' }
  ]
}

async function handleRegister() {
  loading.value = true
  try {
    const data = {
      username: formState.username,
      password: formState.password,
      email: formState.email || undefined,
      role: activeTab.value
    }
    
    if (activeTab.value === 'MERCHANT') {
      data.companyName = formState.companyName
      data.licenseCode = formState.licenseCode
    }

    await register(data)
    message.success('注册成功，请登录')
    router.push('/login')
  } catch (error) {
    console.error('Register failed:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #FF5000 0%, #FF6600 50%, #FF8C00 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
}

.register-box {
  background: #fff;
  border-radius: 16px;
  padding: 40px 48px;
  width: 420px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.2);
}

.register-logo {
  text-align: center;
  margin-bottom: 24px;
}

.logo-icon {
  font-size: 48px;
  color: #FF5000;
}

.register-logo-text {
  font-size: 28px;
  font-weight: bold;
  color: #FF5000;
  margin-top: 8px;
}

.register-title {
  text-align: center;
  font-size: 20px;
  color: #333;
  margin-bottom: 24px;
}

.register-tabs {
  margin-bottom: 24px;
}

.register-form :deep(.ant-input-affix-wrapper-lg) {
  padding: 8px 11px;
}

.register-btn {
  height: 48px;
  font-size: 16px;
  background: #FF5000;
  border-color: #FF5000;
  margin-top: 12px;
}

.register-btn:hover {
  background: #FF6600;
  border-color: #FF6600;
}

.register-footer {
  text-align: center;
  color: #666;
  margin-top: 16px;
}

.register-footer a {
  color: #FF5000;
  margin-left: 4px;
}
</style>
