<template>
  <div class="inventory-list">
    <div class="page-header">
      <h2>库存管理</h2>
    </div>
    
    <!-- Low Stock Alert -->
    <a-alert
      v-if="lowStockProducts.length > 0"
      type="warning"
      show-icon
      :message="`有 ${lowStockProducts.length} 个商品库存不足`"
      style="margin-bottom: 16px"
    />
    
    <a-card title="库存预警" class="inventory-card">
      <template #extra>
        <a-form-item label="预警阈值" style="margin: 0">
          <a-input-number
            v-model:value="threshold"
            :min="1"
            style="width: 100px"
            @change="loadLowStockProducts"
          />
        </a-form-item>
      </template>
      
      <a-table
        :columns="columns"
        :data-source="lowStockProducts"
        :loading="loading"
        :pagination="false"
        row-key="id"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'stock'">
            <a-tag color="red">{{ record.stock }}</a-tag>
          </template>
          
          <template v-if="column.key === 'price'">
            ¥{{ record.price.toFixed(2) }}
          </template>
          
          <template v-if="column.key === 'action'">
            <a-button type="link" size="small" @click="showModal(record)">
              调整库存
            </a-button>
          </template>
        </template>
        
        <template #emptyText>
          <a-empty description="暂无低库存商品" />
        </template>
      </a-table>
    </a-card>
    
    <!-- Stock Adjustment Modal -->
    <a-modal
      v-model:open="modalVisible"
      title="调整库存"
      @ok="handleSubmit"
      :confirm-loading="submitting"
    >
      <a-form layout="vertical">
        <a-form-item label="商品名称">
          <a-input :value="editingProduct?.name" disabled />
        </a-form-item>
        
        <a-form-item label="当前库存">
          <a-tag color="red">{{ editingProduct?.stock }}</a-tag>
        </a-form-item>
        
        <a-form-item label="新库存数量" required>
          <a-input-number
            v-model:value="newStock"
            :min="0"
            style="width: 100%"
            placeholder="请输入新的库存数量"
          />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { getLowStockProducts, updateStock } from '@/services/product'

const loading = ref(false)
const lowStockProducts = ref([])
const threshold = ref(10)
const modalVisible = ref(false)
const submitting = ref(false)
const editingProduct = ref(null)
const newStock = ref(0)

const columns = [
  { title: '商品ID', dataIndex: 'id', key: 'id', width: 80 },
  { title: '商品名称', dataIndex: 'name', key: 'name' },
  { title: '分类', dataIndex: 'categoryName', key: 'categoryName' },
  { title: '价格', key: 'price', dataIndex: 'price' },
  { title: '当前库存', key: 'stock', dataIndex: 'stock' },
  { title: '操作', key: 'action', width: 120 }
]

async function loadLowStockProducts() {
  loading.value = true
  try {
    const res = await getLowStockProducts(threshold.value)
    lowStockProducts.value = res.data
  } catch (error) {
    console.error('Failed to load low stock products:', error)
  } finally {
    loading.value = false
  }
}

function showModal(product) {
  editingProduct.value = product
  newStock.value = product.stock
  modalVisible.value = true
}

async function handleSubmit() {
  if (newStock.value < 0) {
    message.error('库存数量不能为负数')
    return
  }
  
  submitting.value = true
  try {
    await updateStock(editingProduct.value.id, newStock.value)
    message.success('库存更新成功')
    modalVisible.value = false
    loadLowStockProducts()
  } catch (error) {
    console.error('Failed to update stock:', error)
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadLowStockProducts()
})
</script>

<style scoped>
.inventory-list {
  padding: 0;
}

.page-header {
  margin-bottom: 16px;
}

.page-header h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
}

.inventory-card {
  border-radius: 8px;
}
</style>
