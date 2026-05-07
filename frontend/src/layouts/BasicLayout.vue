<template>
  <a-layout class="layout">
    <!-- Sidebar -->
    <a-layout-sider
      v-model:collapsed="collapsed"
      :trigger="null"
      collapsible
      theme="dark"
      :width="220"
    >
      <div class="logo">
        <ShopOutlined />
        <span v-if="!collapsed">在线商城</span>
      </div>
      
      <a-menu
        v-model:selectedKeys="selectedKeys"
        theme="dark"
        mode="inline"
      >
        <a-menu-item key="dashboard" @click="$router.push('/dashboard')">
          <DashboardOutlined />
          <span>仪表盘</span>
        </a-menu-item>
        
        <a-menu-item key="products" @click="$router.push('/products')">
          <ShoppingOutlined />
          <span>商品管理</span>
        </a-menu-item>
        
        <a-menu-item v-if="userStore.isAdmin" key="categories" @click="$router.push('/categories')">
          <AppstoreOutlined />
          <span>分类管理</span>
        </a-menu-item>
        
        <a-menu-item key="cart" @click="$router.push('/cart')">
          <ShoppingCartOutlined />
          <span>购物车</span>
          <a-badge v-if="cartStore.itemCount > 0" :count="cartStore.itemCount" :offset="[10, 0]" />
        </a-menu-item>
        
        <a-menu-item key="orders" @click="$router.push('/orders')">
          <FileTextOutlined />
          <span>订单管理</span>
        </a-menu-item>
        
        <a-menu-item v-if="userStore.isAdmin" key="users" @click="$router.push('/users')">
          <UserOutlined />
          <span>用户管理</span>
        </a-menu-item>
        
        <a-menu-item v-if="userStore.isAdmin" key="inventory" @click="$router.push('/inventory')">
          <InboxOutlined />
          <span>库存管理</span>
        </a-menu-item>
        
        <a-menu-item v-if="userStore.isAdmin" key="statistics" @click="$router.push('/statistics')">
          <BarChartOutlined />
          <span>销售统计</span>
        </a-menu-item>
      </a-menu>
    </a-layout-sider>
    
    <!-- Main Content -->
    <a-layout>
      <!-- Header -->
      <a-layout-header class="header">
        <div class="header-left">
          <MenuFoldOutlined
            v-if="!collapsed"
            class="trigger"
            @click="collapsed = true"
          />
          <MenuUnfoldOutlined
            v-else
            class="trigger"
            @click="collapsed = false"
          />
        </div>
        
        <div class="header-right">
          <a-dropdown>
            <div class="user-info">
              <a-avatar size="small" :style="{ backgroundColor: '#1890ff' }">
                {{ userStore.username.charAt(0).toUpperCase() }}
              </a-avatar>
              <span class="username">{{ userStore.username }}</span>
              <DownOutlined />
            </div>
            <template #overlay>
              <a-menu>
                <a-menu-item key="role">
                  <TagOutlined />
                  <span>{{ userStore.user?.role === 'ADMIN' ? '管理员' : '普通用户' }}</span>
                </a-menu-item>
                <a-menu-divider />
                <a-menu-item key="logout" @click="handleLogout">
                  <LogoutOutlined />
                  <span>退出登录</span>
                </a-menu-item>
              </a-menu>
            </template>
          </a-dropdown>
        </div>
      </a-layout-header>
      
      <!-- Breadcrumb -->
      <div class="breadcrumb-container">
        <a-breadcrumb>
          <a-breadcrumb-item>
            <router-link to="/dashboard">首页</router-link>
          </a-breadcrumb-item>
          <a-breadcrumb-item v-if="$route.meta.title">
            {{ $route.meta.title }}
          </a-breadcrumb-item>
        </a-breadcrumb>
      </div>
      
      <!-- Content -->
      <a-layout-content class="content">
        <router-view />
      </a-layout-content>
      
      <!-- Footer -->
      <a-layout-footer class="footer">
        在线商城管理系统 ©2024 Created with Vue 3 & Ant Design Vue
      </a-layout-footer>
    </a-layout>
  </a-layout>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import { useCartStore } from '@/store/cart'
import {
  MenuFoldOutlined,
  MenuUnfoldOutlined,
  DashboardOutlined,
  ShoppingOutlined,
  AppstoreOutlined,
  ShoppingCartOutlined,
  FileTextOutlined,
  UserOutlined,
  InboxOutlined,
  BarChartOutlined,
  DownOutlined,
  LogoutOutlined,
  TagOutlined,
  ShopOutlined
} from '@ant-design/icons-vue'

const route = useRoute()
const userStore = useUserStore()
const cartStore = useCartStore()

const collapsed = ref(false)
const selectedKeys = ref(['dashboard'])

// Update selected menu key based on route
watch(
  () => route.path,
  (path) => {
    if (path.startsWith('/dashboard')) selectedKeys.value = ['dashboard']
    else if (path.startsWith('/products')) selectedKeys.value = ['products']
    else if (path.startsWith('/categories')) selectedKeys.value = ['categories']
    else if (path.startsWith('/cart')) selectedKeys.value = ['cart']
    else if (path.startsWith('/orders')) selectedKeys.value = ['orders']
    else if (path.startsWith('/users')) selectedKeys.value = ['users']
    else if (path.startsWith('/inventory')) selectedKeys.value = ['inventory']
    else if (path.startsWith('/statistics')) selectedKeys.value = ['statistics']
  },
  { immediate: true }
)

onMounted(() => {
  if (userStore.isLoggedIn) {
    cartStore.fetchCart()
  }
})

function handleLogout() {
  userStore.logout()
}
</script>

<style scoped>
.layout {
  min-height: 100vh;
}

.logo {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #fff;
  font-size: 18px;
  font-weight: 600;
  background: rgba(255, 255, 255, 0.05);
}

.logo :deep(.anticon) {
  font-size: 24px;
}

.header {
  background: #fff;
  padding: 0 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.header-left {
  display: flex;
  align-items: center;
}

.trigger {
  font-size: 18px;
  cursor: pointer;
  transition: color 0.3s;
  padding: 0 12px;
}

.trigger:hover {
  color: #1890ff;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 0 12px;
}

.username {
  margin-left: 8px;
}

.breadcrumb-container {
  padding: 16px 24px 0;
  background: #f0f2f5;
}

.content {
  margin: 24px;
  padding: 24px;
  background: #fff;
  border-radius: 8px;
  min-height: calc(100vh - 200px);
}

.footer {
  text-align: center;
  color: rgba(0, 0, 0, 0.45);
  background: #f0f2f5;
}

:deep(.ant-menu-item .ant-badge) {
  margin-left: 8px;
}
</style>
