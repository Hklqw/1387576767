<template>
  <div class="product-list-page">
    <!-- 筛选栏 -->
    <div class="filter-bar">
      <div class="filter-left">
        <span class="filter-label">共 {{ pagination.total }} 件商品</span>
      </div>
      <div class="filter-right">
        <a-select
          v-model:value="sortBy"
          style="width: 150px"
          @change="handleSort"
        >
          <a-select-option value="default">默认排序</a-select-option>
          <a-select-option value="price_asc">价格从低到高</a-select-option>
          <a-select-option value="price_desc">价格从高到低</a-select-option>
          <a-select-option value="sales">销量优先</a-select-option>
        </a-select>
      </div>
    </div>

    <!-- 商品网格 -->
    <div class="product-grid" v-if="!loading && products.length > 0">
      <div 
        v-for="product in products" 
        :key="product.id"
        class="product-card"
        @click="goToDetail(product.id)"
      >
        <div class="product-image-wrapper">
          <img 
            :src="getImageUrl(product.imageUrl)" 
            :alt="product.name"
            class="product-image"
          />
          <div class="product-tags" v-if="product.stock <= 10 && product.stock > 0">
            <span class="tag-low-stock">库存紧张</span>
          </div>
          <div class="product-tags" v-if="product.stock === 0">
            <span class="tag-out-stock">已售罄</span>
          </div>
        </div>
        <div class="product-info">
          <div class="product-title">{{ product.name }}</div>
          <div class="product-desc" v-if="product.description">
            {{ product.description }}
          </div>
          <div class="product-price-row">
            <div class="product-price">
              <span class="price-symbol">¥</span>
              <span class="price-value">{{ product.price.toFixed(2) }}</span>
            </div>
            <a-button 
              type="primary" 
              size="small"
              :disabled="product.stock === 0"
              @click.stop="addToCart(product)"
            >
              <ShoppingCartOutlined /> 加入购物车
            </a-button>
          </div>
          <div class="product-meta">
            <span class="product-category">{{ product.categoryName || '未分类' }}</span>
            <span class="product-stock">库存: {{ product.stock }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <div class="empty-state" v-if="!loading && products.length === 0">
      <a-empty description="暂无商品" />
    </div>

    <!-- 加载中 -->
    <div class="loading-container" v-if="loading">
      <a-spin size="large" />
    </div>

    <!-- 分页 -->
    <div class="pagination-wrapper" v-if="pagination.total > 0">
      <a-pagination
        v-model:current="pagination.current"
        :total="pagination.total"
        :page-size="pagination.pageSize"
        :show-size-changer="false"
        show-quick-jumper
        @change="handlePageChange"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { useCartStore } from '@/store/cart'
import { useUserStore } from '@/store/user'
import { getProducts } from '@/services/product'
import { ShoppingCartOutlined } from '@ant-design/icons-vue'
import { getImageUrl } from '@/utils/image'

const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()
const userStore = useUserStore()

const loading = ref(false)
const products = ref([])
const sortBy = ref('default')

const pagination = reactive({
  current: 1,
  pageSize: 20,
  total: 0
})

async function loadProducts() {
  loading.value = true
  try {
    const params = {
      page: pagination.current - 1,
      size: pagination.pageSize,
      status: 1,
      keyword: route.query.keyword || undefined,
      categoryId: route.query.categoryId || undefined
    }
    
    const res = await getProducts(params)
    products.value = res.data?.content || []
    pagination.total = res.data?.totalElements || 0
    
    // 排序
    if (sortBy.value === 'price_asc') {
      products.value.sort((a, b) => a.price - b.price)
    } else if (sortBy.value === 'price_desc') {
      products.value.sort((a, b) => b.price - a.price)
    }
  } catch (error) {
    console.error('Failed to load products:', error)
  } finally {
    loading.value = false
  }
}

function handlePageChange(page) {
  pagination.current = page
  loadProducts()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

function handleSort() {
  loadProducts()
}

function goToDetail(id) {
  router.push(`/products/${id}`)
}

async function addToCart(product) {
  if (!userStore.isLoggedIn) {
    message.warning('请先登录')
    router.push('/login')
    return
  }
  
  try {
    await cartStore.addToCart(product.id, 1)
    message.success('已添加到购物车')
  } catch (error) {
    console.error('Failed to add to cart:', error)
  }
}

watch(
  () => route.query,
  () => {
    pagination.current = 1
    loadProducts()
  }
)

onMounted(() => {
  loadProducts()
})
</script>

<style scoped>
.product-list-page {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  min-height: 600px;
}

.filter-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 24px;
}

.filter-label {
  color: #666;
  font-size: 14px;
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

.product-image-wrapper {
  position: relative;
}

.product-image {
  width: 100%;
  aspect-ratio: 1;
  object-fit: cover;
  background: #f8f8f8;
}

.product-tags {
  position: absolute;
  top: 8px;
  left: 8px;
}

.tag-low-stock {
  background: #faad14;
  color: #fff;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.tag-out-stock {
  background: #999;
  color: #fff;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.product-info {
  padding: 12px;
}

.product-title {
  font-size: 14px;
  color: #333;
  margin-bottom: 4px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.4;
  height: 40px;
}

.product-desc {
  font-size: 12px;
  color: #999;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-price-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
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
  font-size: 12px;
  color: #999;
}

.empty-state {
  padding: 80px 0;
}

.loading-container {
  display: flex;
  justify-content: center;
  padding: 80px 0;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}

@media (max-width: 1200px) {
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
