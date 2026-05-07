<template>
  <div>
    <a-card :bordered="false">
      <a-table
        :columns="columns"
        :data-source="products"
        :loading="loading"
        :pagination="pagination"
        @change="handleTableChange"
        rowKey="id"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'image'">
            <img :src="getImageUrl(record.imageUrl)" alt="img" style="width: 50px; height: 50px; object-fit: cover" />
          </template>
           <template v-if="column.key === 'stock'">
               <!-- Simple inline edit or display -->
               <a-input-number 
                v-if="record.editing" 
                v-model:value="record.tempStock" 
                size="small" 
                :min="0"
                style="width: 100px" 
               />
               <span v-else>{{ record.stock }}</span>
           </template>
          <template v-if="column.key === 'action'">
            <template v-if="record.editing">
                <a @click="saveStock(record)">保存</a>
                <a-divider type="vertical" />
                <a @click="cancelEdit(record)">取消</a>
            </template>
            <template v-else>
                <a @click="startEdit(record)">调整库存</a>
            </template>
          </template>
        </template>
      </a-table>
    </a-card>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue';
import { message } from 'ant-design-vue';
import { getProducts, updateProduct } from '@/services/product';
import { getImageUrl } from '@/utils/image';

const loading = ref(false);
const products = ref([]);
const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
});

const columns = [
  {
    title: '商品图片',
    key: 'image',
  },
  {
    title: '商品名称',
    dataIndex: 'name',
    key: 'name',
  },
  {
    title: '当前库存',
    dataIndex: 'stock',
    key: 'stock',
  },
  {
    title: '操作',
    key: 'action',
  },
];

const fetchProducts = async () => {
  loading.value = true;
  try {
    const res = await getProducts({
      page: pagination.current - 1,
      size: pagination.pageSize,
    });
    products.value = res.data.content.map(p => ({
        ...p,
        editing: false,
        tempStock: p.stock
    }));
    pagination.total = res.data.totalElements;
  } catch (error) {
    message.error('获取库存列表失败');
  } finally {
    loading.value = false;
  }
};

const handleTableChange = (pag) => {
  pagination.current = pag.current;
  pagination.pageSize = pag.pageSize;
  fetchProducts();
};

const startEdit = (record) => {
    record.editing = true;
    record.tempStock = record.stock;
};

const cancelEdit = (record) => {
    record.editing = false;
};

const saveStock = async (record) => {
    try {
        // Construct minimum requirement for update if backend allows, or full object
        const request = {
            ...record,
            stock: record.tempStock
        };
        // Backend expects full DTO likely, but let's try. 
        // Note: In real app, we should use a dedicated patch endpoint for inventory.
        await updateProduct(record.id, request);
        
        record.stock = record.tempStock;
        record.editing = false;
        message.success('库存更新成功');
    } catch (error) {
        message.error('更新失败');
    }
};

onMounted(() => {
  fetchProducts();
});
</script>
