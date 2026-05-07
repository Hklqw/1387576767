<template>
  <div class="taobao-layout">
    <!-- 顶部小导航 -->
    <div class="top-header">
      <div class="header-container">
        <div class="top-left">
          <span>欢迎来到在线商城！</span>
        </div>
        <div class="top-right">
          <template v-if="userStore.isLoggedIn">
            <span>Hi, {{ userStore.username }}</span>
            <a-divider type="vertical" style="background: rgba(255,255,255,0.3)" />
            <a @click="userStore.logout">退出</a>
          </template>
          <template v-else>
            <router-link to="/login">登录</router-link>
            <a-divider type="vertical" style="background: rgba(255,255,255,0.3)" />
            <router-link to="/register">注册</router-link>
          </template>
          <a-divider type="vertical" style="background: rgba(255,255,255,0.3)" />
          <router-link to="/orders">我的订单</router-link>
          <template v-if="userStore.hasDashboardAccess">
            <a-divider type="vertical" style="background: rgba(255,255,255,0.3)" />
            <router-link to="/admin">商家中心</router-link>
          </template>
        </div>
      </div>
    </div>

    <!-- 主导航 -->
    <header class="main-header">
      <div class="header-container">
        <router-link to="/" class="logo">
          <ShopOutlined class="logo-icon" />
          <span>淘乐购</span>
        </router-link>

        <div class="search-box">
          <input 
            v-model="searchKeyword"
            type="text" 
            class="search-input" 
            placeholder="搜索商品..."
            @keyup.enter="handleSearch"
          />
          <button class="search-btn" @click="handleSearch">
            <SearchOutlined /> 搜索
          </button>
        </div>

        <div class="header-actions">
          <div v-if="userStore.isLoggedIn" class="header-action-item" @click="$router.push('/messages')">
            <MessageOutlined class="header-action-icon" />
            <span>消息</span>
          </div>
          <div class="header-action-item" @click="$router.push('/cart')">
            <div class="cart-badge">
              <ShoppingCartOutlined class="header-action-icon" />
              <span v-if="cartStore.itemCount > 0" class="cart-count">
                {{ cartStore.itemCount > 99 ? '99+' : cartStore.itemCount }}
              </span>
            </div>
            <span>购物车</span>
          </div>
          <div class="header-action-item" @click="$router.push('/orders')">
            <FileTextOutlined class="header-action-icon" />
            <span>订单</span>
          </div>
          <div v-if="userStore.isLoggedIn" class="header-action-item" @click="$router.push('/profile')">
            <UserOutlined class="header-action-icon" />
            <span>我的</span>
          </div>
        </div>
      </div>
    </header>

    <!-- 分类导航 -->
    <nav class="category-nav">
      <div class="category-container">
        <ul class="category-list">
          <li 
            class="category-item category-item-all"
            @click="$router.push('/products')"
          >
            <AppstoreOutlined /> 全部商品
          </li>
          <li 
            v-for="cat in categories" 
            :key="cat.id"
            class="category-item"
            :class="{ active: currentCategory === cat.id }"
            @click="selectCategory(cat.id)"
          >
            {{ cat.name }}
          </li>
        </ul>
      </div>
    </nav>

    <!-- 主内容 -->
    <main class="main-content">
      <router-view />
    </main>

    <!-- 页脚 -->
    <footer class="footer">
      <div class="footer-container">
        <div class="footer-links">
          <router-link to="/page/about" class="footer-link">关于我们</router-link>
          <router-link to="/page/contact" class="footer-link">联系客服</router-link>
          <router-link to="/page/help" class="footer-link">帮助中心</router-link>
          <router-link to="/page/merchant" class="footer-link">商家入驻</router-link>
          <router-link to="/page/privacy" class="footer-link">隐私政策</router-link>
        </div>
        <div class="footer-copyright">
          © 2024 淘乐购 - 在线商城管理系统 | Powered by Vue 3 & Spring Boot
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { useCartStore } from '@/store/cart'
import { getCategories } from '@/services/category'
import {
  ShopOutlined,
  SearchOutlined,
  ShoppingCartOutlined,
  FileTextOutlined,
  UserOutlined,
  AppstoreOutlined,
  MessageOutlined
} from '@ant-design/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const searchKeyword = ref('')
const categories = ref([])
const currentCategory = ref(null)

async function loadCategories() {
  try {
    const res = await getCategories()
    categories.value = res.data || []
  } catch (error) {
    console.error('Failed to load categories:', error)
  }
}

function handleSearch() {
  if (searchKeyword.value.trim()) {
    router.push({
      path: '/products',
      query: { keyword: searchKeyword.value.trim() }
    })
  }
}

function selectCategory(categoryId) {
  currentCategory.value = categoryId
  router.push({
    path: '/products',
    query: { categoryId }
  })
}

onMounted(() => {
  loadCategories()
  if (userStore.isLoggedIn) {
    cartStore.fetchCart()
  }
})
</script>

<style scoped>
.taobao-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.top-header {
  background: linear-gradient(to right, #FF5000, #FF6600);
  color: #fff;
  font-size: 12px;
}

.top-header .header-container {
  display: flex;
  justify-content: space-between;
  padding: 8px 24px;
}

.top-header a,
.top-header span {
  color: #fff;
  text-decoration: none;
}

.top-header a:hover {
  text-decoration: underline;
}

.top-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.main-content {
  flex: 1;
}
</style>
