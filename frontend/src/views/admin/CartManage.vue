<template>
  <div>
    <a-card :bordered="false" title="全站购物车监控">
      <template #extra>
         <a-button type="primary" @click="fetchCartItems">刷新数据</a-button>
      </template>
      
      <a-table
        :columns="columns"
        :data-source="cartItems"
        :loading="loading"
        rowKey="id"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'image'">
             <img :src="record.productImage" alt="img" style="width: 40px; height: 40px; object-fit: cover" />
          </template>
          <template v-if="column.key === 'price'">
            ¥{{ record.productPrice }}
          </template>
           <template v-if="column.key === 'subtotal'">
            ¥{{ record.subtotal }}
          </template>
        </template>
      </a-table>
    </a-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { message } from 'ant-design-vue';
import request from '@/utils/request'; // Direct request usage for new endpoint

const loading = ref(false);
const cartItems = ref([]);

const columns = [
  {
    title: '用户',
    dataIndex: 'username',
    key: 'username',
  },
  {
    title: '商品图片',
    key: 'image',
  },
  {
    title: '商品名称',
    dataIndex: 'productName',
    key: 'productName',
  },
  {
    title: '单价',
    key: 'price',
    dataIndex: 'productPrice',
  },
  {
    title: '数量',
    dataIndex: 'quantity',
    key: 'quantity',
  },
  {
    title: '小计',
    key: 'subtotal',
    dataIndex: 'subtotal',
  },
  {
    title: '加入时间',
    dataIndex: 'createdAt',
    key: 'createdAt',
  },
];

const fetchCartItems = async () => {
  loading.value = true;
  try {
    const res = await request.get('/cart/all');
    if (res.code === 200) {
        cartItems.value = res.data;
    } else {
        message.warning(res.message);
    }
  } catch (error) {
    message.error('获取购物车数据失败');
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  fetchCartItems();
});
</script>
