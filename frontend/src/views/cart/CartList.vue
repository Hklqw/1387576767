<template>
  <div class="cart-page">
    <div class="cart-header">
      <h2>我的购物车</h2>
      <span class="cart-count">共 {{ cartStore.itemCount }} 件商品</span>
    </div>
    
    <a-spin :spinning="cartStore.loading">
      <template v-if="cartStore.items.length > 0">
        <div class="cart-list">
          <div class="cart-list-header">
            <a-checkbox 
              :checked="isAllSelected"
              :indeterminate="isIndeterminate"
              @change="handleSelectAll"
            >
              全选
            </a-checkbox>
            <span class="header-col product">商品信息</span>
            <span class="header-col price">单价</span>
            <span class="header-col quantity">数量</span>
            <span class="header-col subtotal">小计</span>
            <span class="header-col action">操作</span>
          </div>
          
          <div 
            v-for="item in cartStore.items" 
            :key="item.id"
            class="cart-item"
          >
            <a-checkbox
              :checked="selectedIds.includes(item.id)"
              @change="(e) => handleSelect(item.id, e.target.checked)"
            />
            
            <div class="item-product">
              <img 
                :src="getImageUrl(item.productImage)" 
                class="item-image"
              />
              <div class="item-info">
                <div class="item-name">{{ item.productName }}</div>
              </div>
            </div>
            
            <div class="item-price">
              ¥{{ item.productPrice.toFixed(2) }}
            </div>
            
            <div class="item-quantity">
              <a-input-number
                :value="item.quantity"
                :min="1"
                :max="item.productStock || 99"
                @change="(val) => handleQuantityChange(item.id, val)"
              />
            </div>
            
            <div class="item-subtotal">
              ¥{{ item.subtotal.toFixed(2) }}
            </div>
            
            <div class="item-action">
              <a-button 
                type="link" 
                danger 
                @click="handleRemove(item.id)"
              >
                删除
              </a-button>
            </div>
          </div>
        </div>
        
        <!-- 结算栏 -->
        <div class="cart-footer">
          <div class="footer-left">
            <a-checkbox
              :checked="isAllSelected"
              :indeterminate="isIndeterminate"
              @change="handleSelectAll"
            >
              全选
            </a-checkbox>
            <a-button type="link" @click="handleClearSelected" v-if="selectedIds.length > 0">
              删除选中
            </a-button>
            <a-popconfirm
              title="确定要清空购物车吗？"
              @confirm="handleClearAll"
            >
              <a-button type="link">清空购物车</a-button>
            </a-popconfirm>
          </div>
          
          <div class="footer-right">
            <div class="selected-info">
              已选 <span class="selected-count">{{ selectedIds.length }}</span> 件
            </div>
            <div class="total-info">
              合计：<span class="total-price">¥{{ selectedTotal.toFixed(2) }}</span>
            </div>
            <a-button
              type="primary"
              size="large"
              class="checkout-btn"
              :disabled="selectedIds.length === 0"
              :loading="checkoutLoading"
              @click="handleCheckout"
            >
              结算 ({{ selectedIds.length }})
            </a-button>
          </div>
        </div>
      </template>
      
      <template v-else>
        <div class="empty-cart">
          <ShoppingCartOutlined class="empty-icon" />
          <p>购物车还是空的</p>
          <a-button type="primary" @click="$router.push('/products')">
            去购物
          </a-button>
        </div>
      </template>
    </a-spin>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { useCartStore } from '@/store/cart'
import { createOrder } from '@/services/order'
import { ShoppingCartOutlined } from '@ant-design/icons-vue'
import { getImageUrl } from '@/utils/image'

const router = useRouter()
const cartStore = useCartStore()

const selectedIds = ref([])
const checkoutLoading = ref(false)

const isAllSelected = computed(() =>
  cartStore.items.length > 0 && selectedIds.value.length === cartStore.items.length
)

const isIndeterminate = computed(() =>
  selectedIds.value.length > 0 && selectedIds.value.length < cartStore.items.length
)

const selectedTotal = computed(() => {
  return cartStore.items
    .filter(item => selectedIds.value.includes(item.id))
    .reduce((sum, item) => sum + parseFloat(item.subtotal), 0)
})

function handleSelect(id, checked) {
  if (checked) {
    selectedIds.value.push(id)
  } else {
    selectedIds.value = selectedIds.value.filter(i => i !== id)
  }
}

function handleSelectAll(e) {
  if (e.target.checked) {
    selectedIds.value = cartStore.items.map(item => item.id)
  } else {
    selectedIds.value = []
  }
}

async function handleQuantityChange(id, quantity) {
  if (quantity && quantity > 0) {
    await cartStore.updateItem(id, quantity)
  }
}

async function handleRemove(id) {
  await cartStore.removeItem(id)
  selectedIds.value = selectedIds.value.filter(i => i !== id)
  message.success('已删除')
}

async function handleClearSelected() {
  for (const id of selectedIds.value) {
    await cartStore.removeItem(id)
  }
  selectedIds.value = []
  message.success('删除成功')
}

async function handleClearAll() {
  await cartStore.clearCart()
  selectedIds.value = []
  message.success('购物车已清空')
}

async function handleCheckout() {
  if (selectedIds.value.length === 0) {
    message.warning('请选择商品')
    return
  }
  
  checkoutLoading.value = true
  try {
    const res = await createOrder({ cartItemIds: selectedIds.value })
    message.success('订单创建成功')
    await cartStore.fetchCart()
    selectedIds.value = []
    router.push(`/orders/${res.data.id}`)
  } catch (error) {
    console.error('Checkout failed:', error)
  } finally {
    checkoutLoading.value = false
  }
}

onMounted(() => {
  cartStore.fetchCart()
})
</script>

<style scoped>
.cart-page {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
}

.cart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 16px;
  border-bottom: 2px solid #FF5000;
  margin-bottom: 16px;
}

.cart-header h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #333;
}

.cart-count {
  color: #999;
}

.cart-list-header {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  background: #f5f5f5;
  border-radius: 4px;
  font-size: 14px;
  color: #666;
  gap: 16px;
}

.header-col.product {
  flex: 1;
  padding-left: 32px;
}

.header-col.price,
.header-col.quantity,
.header-col.subtotal,
.header-col.action {
  width: 120px;
  text-align: center;
}

.cart-item {
  display: flex;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;
  gap: 16px;
}

.item-product {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 16px;
}

.item-image {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
  border: 1px solid #f0f0f0;
}

.item-name {
  font-size: 14px;
  color: #333;
}

.item-price,
.item-quantity,
.item-subtotal,
.item-action {
  width: 120px;
  text-align: center;
}

.item-subtotal {
  color: #FF5000;
  font-size: 16px;
  font-weight: 600;
}

.cart-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  background: #FFF5F0;
  border-radius: 8px;
  margin-top: 24px;
}

.footer-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.footer-right {
  display: flex;
  align-items: center;
  gap: 24px;
}

.selected-count {
  color: #FF5000;
  font-weight: 600;
}

.total-price {
  font-size: 24px;
  font-weight: bold;
  color: #FF5000;
}

.checkout-btn {
  height: 48px;
  padding: 0 48px;
  font-size: 16px;
  background: #FF5000;
  border-color: #FF5000;
}

.checkout-btn:hover {
  background: #FF6600;
  border-color: #FF6600;
}

.empty-cart {
  text-align: center;
  padding: 80px 0;
}

.empty-icon {
  font-size: 80px;
  color: #ddd;
}

.empty-cart p {
  color: #999;
  margin: 24px 0;
  font-size: 16px;
}
</style>
