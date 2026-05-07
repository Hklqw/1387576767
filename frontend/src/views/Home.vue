<template>
  <div class="home-page">
    <!-- 轮播区域 -->
    <section class="banner-section">
      <div class="side-category">
        <div 
          v-for="cat in categories" 
          :key="cat.id"
          class="side-category-item"
          @click="goToCategory(cat.id)"
        >
          <span>{{ cat.name }}</span>
          <RightOutlined style="font-size: 12px; color: #999" />
        </div>
      </div>
      
      <div class="main-banner">
        <a-carousel autoplay :dots="true">
          <div class="banner-slide">
            <div class="banner-content">
              <h2>🎉 新品上市</h2>
              <p>精选好物，品质保证</p>
            </div>
          </div>
          <div class="banner-slide banner-slide-2">
            <div class="banner-content">
              <h2>🔥 限时特惠</h2>
              <p>全场商品低至5折</p>
            </div>
          </div>
          <div class="banner-slide banner-slide-3">
            <div class="banner-content">
              <h2>✨ 品质生活</h2>
              <p>开启美好购物之旅</p>
            </div>
          </div>
        </a-carousel>
      </div>
      
      <div class="side-panel">
        <div class="side-panel-card user-panel" v-if="userStore.isLoggedIn">
          <div class="user-avatar">
            <a-avatar :size="48" style="background-color: #FF5000">
              {{ userStore.username.charAt(0).toUpperCase() }}
            </a-avatar>
          </div>
          <div class="user-name">Hi, {{ userStore.username }}</div>
          <div class="user-actions">
            <a-button size="small" @click="$router.push('/orders')">我的订单</a-button>
            <a-button size="small" @click="$router.push('/cart')">购物车</a-button>
          </div>
        </div>
        <div class="side-panel-card user-panel" v-else>
          <div class="login-prompt">登录后查看更多精彩</div>
          <a-button type="primary" block @click="$router.push('/login')">
            立即登录
          </a-button>
        </div>
        
        <div class="side-panel-card notice-panel">
          <div class="notice-title">📢 公告</div>
          <div class="notice-item">春节期间正常发货</div>
          <div class="notice-item">新用户专享优惠</div>
        </div>
      </div>
    </section>

    <!-- 热销商品 -->
    <section class="content-section">
      <h2 class="section-title">
        <FireOutlined class="section-title-icon" />
        热销商品
      </h2>
      
      <div class="product-grid" v-if="!loading">
        <div 
          v-for="product in hotProducts" 
          :key="product.id"
          class="product-card"
          @click="goToProduct(product.id)"
        >
          <img 
            :src="getImageUrl(product.imageUrl)" 
            :alt="product.name"
            class="product-image"
          />
          <div class="product-info">
            <div class="product-title">{{ product.name }}</div>
            <div class="product-price">
              <span class="price-symbol">¥</span>
              <span class="price-value">{{ product.price.toFixed(2) }}</span>
            </div>
            <div class="product-meta">
              <span class="product-sales">已售 {{ getRandomSales() }}</span>
              <span class="product-shop">
                <ShopOutlined /> 官方店铺
              </span>
            </div>
          </div>
        </div>
      </div>
      
      <div v-else class="loading-container">
        <a-spin size="large" />
      </div>
      
      <div class="view-more" v-if="hotProducts.length > 0">
        <a-button type="link" @click="$router.push('/products')">
          查看更多商品 <RightOutlined />
        </a-button>
      </div>
    </section>

    <!-- 分类商品 -->
    <section class="content-section" v-for="cat in categoriesWithProducts" :key="cat.id">
      <h2 class="section-title">
        <AppstoreOutlined class="section-title-icon" />
        {{ cat.name }}
      </h2>
      
      <div class="product-grid">
        <div 
          v-for="product in cat.products" 
          :key="product.id"
          class="product-card"
          @click="goToProduct(product.id)"
        >
          <img 
            :src="getImageUrl(product.imageUrl)" 
            :alt="product.name"
            class="product-image"
          />
          <div class="product-info">
            <div class="product-title">{{ product.name }}</div>
            <div class="product-price">
              <span class="price-symbol">¥</span>
              <span class="price-value">{{ product.price.toFixed(2) }}</span>
            </div>
            <div class="product-meta">
              <span class="product-sales">库存 {{ product.stock }}</span>
            </div>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getProducts } from '@/services/product'
import { getCategories } from '@/services/category'
import { getImageUrl } from '@/utils/image'
import {
  FireOutlined,
  RightOutlined,
  ShopOutlined,
  AppstoreOutlined
} from '@ant-design/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const categories = ref([])
const allProducts = ref([])

const hotProducts = computed(() => {
  return allProducts.value.slice(0, 10)
})

const categoriesWithProducts = computed(() => {
  return categories.value.slice(0, 3).map(cat => ({
    ...cat,
    products: allProducts.value
      .filter(p => p.categoryId === cat.id)
      .slice(0, 5)
  })).filter(cat => cat.products.length > 0)
})

function getRandomSales() {
  return Math.floor(Math.random() * 1000 + 100)
}

function goToCategory(categoryId) {
  router.push({ path: '/products', query: { categoryId } })
}

function goToProduct(productId) {
  router.push(`/products/${productId}`)
}

async function loadData() {
  loading.value = true
  try {
    const [catRes, prodRes] = await Promise.all([
      getCategories(),
      getProducts({ page: 0, size: 50, status: 1 })
    ])
    categories.value = catRes.data || []
    allProducts.value = prodRes.data?.content || []
  } catch (error) {
    console.error('Failed to load data:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.home-page {
  padding-bottom: 24px;
}

.banner-section {
  display: grid;
  grid-template-columns: 200px 1fr 200px;
  gap: 12px;
  margin-bottom: 32px;
}

.side-category {
  background: #fff;
  border-radius: 8px;
  padding: 12px 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  max-height: 320px;
  overflow-y: auto;
}

.side-category-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 16px;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 14px;
}

.side-category-item:hover {
  background: #FFF5F0;
  color: #FF5000;
}

.main-banner {
  border-radius: 8px;
  overflow: hidden;
  height: 320px;
}

.main-banner :deep(.ant-carousel) {
  height: 100%;
}

.main-banner :deep(.slick-slide) {
  height: 320px;
}

.banner-slide {
  height: 320px;
  background: linear-gradient(135deg, #FF5000 0%, #FF6600 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.banner-slide-2 {
  background: linear-gradient(135deg, #FF6600 0%, #FF8C00 100%);
}

.banner-slide-3 {
  background: linear-gradient(135deg, #FF8C00 0%, #FFA500 100%);
}

.banner-content {
  text-align: center;
  color: #fff;
}

.banner-content h2 {
  font-size: 36px;
  margin-bottom: 16px;
}

.banner-content p {
  font-size: 18px;
  opacity: 0.9;
}

.side-panel {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.side-panel-card {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.user-panel {
  text-align: center;
}

.user-avatar {
  margin-bottom: 12px;
}

.user-name {
  font-size: 14px;
  color: #333;
  margin-bottom: 12px;
}

.user-actions {
  display: flex;
  gap: 8px;
  justify-content: center;
}

.login-prompt {
  font-size: 14px;
  color: #666;
  margin-bottom: 12px;
}

.notice-panel {
  flex: 1;
}

.notice-title {
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 8px;
  color: #333;
}

.notice-item {
  font-size: 12px;
  color: #666;
  padding: 4px 0;
  border-bottom: 1px dashed #eee;
}

.content-section {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  margin-bottom: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.section-title {
  font-size: 20px;
  font-weight: 600;
  color: #333;
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.section-title-icon {
  color: #FF5000;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 16px;
}

.product-card {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;
  border: 1px solid #f0f0f0;
}

.product-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
  border-color: #FF5000;
}

.product-image {
  width: 100%;
  aspect-ratio: 1;
  object-fit: cover;
  background: #f8f8f8;
}

.product-info {
  padding: 12px;
}

.product-title {
  font-size: 14px;
  color: #333;
  margin-bottom: 8px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.4;
  height: 40px;
}

.product-price {
  display: flex;
  align-items: baseline;
  gap: 2px;
}

.price-symbol {
  font-size: 12px;
  color: #FF5000;
}

.price-value {
  font-size: 20px;
  font-weight: bold;
  color: #FF5000;
}

.product-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 8px;
  font-size: 12px;
  color: #999;
}

.loading-container {
  display: flex;
  justify-content: center;
  padding: 48px;
}

.view-more {
  text-align: center;
  margin-top: 24px;
}

@media (max-width: 1200px) {
  .banner-section {
    grid-template-columns: 1fr;
  }
  
  .side-category,
  .side-panel {
    display: none;
  }
  
  .product-grid {
    grid-template-columns: repeat(4, 1fr);
  }
}

@media (max-width: 768px) {
  .product-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
