<template>
  <div class="product-detail-page">
    <a-spin :spinning="loading">
      <div class="product-container" v-if="product">
        <!-- 商品图片 -->
        <div class="product-gallery">
          <div class="main-image">
            <img 
              :src="getImageUrl(product.imageUrl)" 
              :alt="product.name"
            />
          </div>
        </div>
        
        <!-- 商品信息 -->
        <div class="product-info">
          <h1 class="product-title">
            {{ product.name }}
            <a-tag v-if="product.sellerType === 'OFFICIAL'" color="red">官网直营</a-tag>
            <a-tag v-else color="orange">{{ product.sellerName || '商家自营' }}</a-tag>
          </h1>
          
          <div class="price-section">
            <div class="price-label">价格</div>
            <div class="price-value">
              <span class="symbol">¥</span>
              <span class="number">{{ product.price.toFixed(2) }}</span>
            </div>
          </div>
          
          <div class="info-row">
            <span class="info-label">分类</span>
            <span class="info-value">{{ product.categoryName || '未分类' }}</span>
          </div>
          
          <div class="info-row">
            <span class="info-label">库存</span>
            <span class="info-value" :class="{ 'low-stock': product.stock <= 10 }">
              {{ product.stock > 0 ? `${product.stock} 件` : '已售罄' }}
            </span>
          </div>
          
          <div class="info-row">
            <span class="info-label">状态</span>
            <a-tag :color="product.status === 1 ? 'green' : 'default'">
              {{ product.statusText }}
            </a-tag>
          </div>
          
          <div class="quantity-section">
            <span class="info-label">数量</span>
            <a-input-number 
              v-model:value="quantity" 
              :min="1" 
              :max="product.stock"
              :disabled="product.stock === 0"
            />
            <span class="stock-hint">库存 {{ product.stock }} 件</span>
          </div>
          
          <div class="action-buttons">
            <a-button 
              type="primary" 
              size="large"
              :disabled="product.stock === 0"
              @click="handleAddToCart"
              :loading="addingCart"
            >
              <ShoppingCartOutlined /> 加入购物车
            </a-button>
            <a-button 
              size="large"
              danger
              :disabled="product.stock === 0"
              @click="handleBuyNow"
            >
              立即购买
            </a-button>
          </div>
        </div>
      </div>
      
      <!-- 商品详情 -->
      <div class="detail-section" v-if="product">
        <h2 class="section-title">商品详情</h2>
        <div class="detail-content">
          <p v-if="product.description">{{ product.description }}</p>
          <p v-else class="no-desc">暂无详细描述</p>
        </div>
      </div>
    </a-spin>

    <!-- 客服聊天组件 -->
    <ChatWidget
      v-if="product && userStore.isLoggedIn"
      :seller-id="product.sellerId || 1"
      :seller-name="product.sellerName || '官方客服'"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { useCartStore } from '@/store/cart'
import { useUserStore } from '@/store/user'
import { getProductById } from '@/services/product'
import { ShoppingCartOutlined } from '@ant-design/icons-vue'
import ChatWidget from '@/components/ChatWidget.vue'
import { getImageUrl } from '@/utils/image'

const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()
const userStore = useUserStore()

const loading = ref(false)
const addingCart = ref(false)
const product = ref(null)
const quantity = ref(1)

async function loadProduct() {
  loading.value = true
  try {
    const res = await getProductById(route.params.id)
    product.value = res.data
  } catch (error) {
    console.error('Failed to load product:', error)
    message.error('商品不存在')
  } finally {
    loading.value = false
  }
}

async function handleAddToCart() {
  if (!userStore.isLoggedIn) {
    message.warning('请先登录')
    router.push('/login')
    return
  }
  
  addingCart.value = true
  try {
    await cartStore.addToCart(product.value.id, quantity.value)
    message.success('已添加到购物车')
  } catch (error) {
    console.error('Failed to add to cart:', error)
  } finally {
    addingCart.value = false
  }
}

async function handleBuyNow() {
  if (!userStore.isLoggedIn) {
    message.warning('请先登录')
    router.push('/login')
    return
  }
  
  await handleAddToCart()
  router.push('/cart')
}

onMounted(() => {
  loadProduct()
})
</script>

<style scoped>
.product-detail-page {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
}

.product-container {
  display: grid;
  grid-template-columns: 500px 1fr;
  gap: 48px;
}

.product-gallery {
  position: sticky;
  top: 100px;
}

.main-image {
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid #f0f0f0;
}

.main-image img {
  width: 100%;
  aspect-ratio: 1;
  object-fit: cover;
}

.product-info {
  padding: 16px 0;
}

.product-title {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin-bottom: 24px;
  line-height: 1.4;
}

.price-section {
  background: linear-gradient(135deg, #FFF5F0 0%, #FFEBE0 100%);
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 24px;
}

.price-label {
  font-size: 14px;
  color: #999;
  margin-bottom: 8px;
}

.price-value {
  color: #FF5000;
}

.price-value .symbol {
  font-size: 18px;
  margin-right: 4px;
}

.price-value .number {
  font-size: 36px;
  font-weight: bold;
}

.info-row {
  display: flex;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}

.info-label {
  width: 80px;
  color: #999;
  font-size: 14px;
}

.info-value {
  color: #333;
  font-size: 14px;
}

.info-value.low-stock {
  color: #faad14;
}

.quantity-section {
  display: flex;
  align-items: center;
  padding: 20px 0;
  gap: 16px;
}

.stock-hint {
  color: #999;
  font-size: 12px;
}

.action-buttons {
  display: flex;
  gap: 16px;
  padding-top: 24px;
}

.action-buttons .ant-btn {
  height: 48px;
  padding: 0 48px;
  font-size: 16px;
}

.detail-section {
  margin-top: 48px;
  padding-top: 24px;
  border-top: 1px solid #f0f0f0;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin-bottom: 24px;
  padding-left: 12px;
  border-left: 4px solid #FF5000;
}

.detail-content {
  line-height: 1.8;
  color: #666;
}

.no-desc {
  color: #999;
  text-align: center;
  padding: 48px 0;
}

@media (max-width: 768px) {
  .product-container {
    grid-template-columns: 1fr;
    gap: 24px;
  }
  
  .product-gallery {
    position: static;
  }
}
</style>
