<template>
  <div>
    <a-card :bordered="false">
      <!-- Tabs for Admin to separate product types -->
      <a-tabs v-if="userStore.isAdmin" v-model:activeKey="activeTab" @change="handleTabChange" style="margin-bottom: 16px">
        <a-tab-pane key="OFFICIAL" tab="官网直营" />
        <a-tab-pane key="MERCHANT" tab="商家商品" />
        <a-tab-pane key="" tab="全部商品" />
      </a-tabs>

      <div class="table-page-search-wrapper">
        <a-form layout="inline">
          <a-row :gutter="48">
            <a-col :md="8" :sm="24">
              <a-form-item label="关键词">
                <a-input v-model:value="queryParam.keyword" placeholder="请输入商品名称" />
              </a-form-item>
            </a-col>
            <a-col :md="8" :sm="24">
              <span class="table-page-search-submitButtons">
                <a-button type="primary" @click="handleSearch">查询</a-button>
                <a-button style="margin-left: 8px" @click="handleReset">重置</a-button>
                <a-button type="primary" style="margin-left: 24px" @click="$router.push('/admin/products/create')">
                  <plus-outlined /> 新建商品
                </a-button>
              </span>
            </a-col>
          </a-row>
        </a-form>
      </div>

      <a-table
        :columns="columns"
        :data-source="products"
        :loading="loading"
        :pagination="pagination"
        @change="handleTableChange"
        rowKey="id"
        style="margin-top: 24px"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'image'">
            <img :src="getImageUrl(record.imageUrl)" alt="img" style="width: 50px; height: 50px; object-fit: cover" />
          </template>
          <template v-if="column.key === 'price'">
            ¥{{ record.price }}
          </template>
          <template v-if="column.key === 'status'">
            <a-tag :color="record.status === 1 ? 'green' : 'red'">
              {{ record.status === 1 ? '上架' : '下架' }}
            </a-tag>
          </template>
          <template v-if="column.key === 'action'">
            <span>
              <a @click="$router.push(`/admin/products/${record.id}/edit`)">编辑</a>
              <a-divider type="vertical" />
              <a-popconfirm title="确定删除吗?" @confirm="handleDelete(record.id)">
                <a style="color: #ff4d4f">删除</a>
              </a-popconfirm>
              <a-divider type="vertical" />
              <a @click="toggleStatus(record)">
                {{ record.status === 1 ? '下架' : '上架' }}
              </a>
            </span>
          </template>
        </template>
      </a-table>
    </a-card>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue';
import { message } from 'ant-design-vue';
import { PlusOutlined } from '@ant-design/icons-vue';
import { getMyProducts, deleteProduct, updateProduct } from '@/services/product';
import { useUserStore } from '@/store/user';
import { getImageUrl } from '@/utils/image';

const userStore = useUserStore();
const loading = ref(false);
const products = ref([]);
const activeTab = ref('OFFICIAL');
const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
});

const queryParam = reactive({
  keyword: '',
  status: null,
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
    title: '价格',
    key: 'price',
    dataIndex: 'price',
  },
  {
    title: '库存',
    dataIndex: 'stock',
    key: 'stock',
  },
  {
    title: '分类',
    dataIndex: 'categoryName',
    key: 'categoryName',
  },
  {
    title: '来源',
    dataIndex: 'sellerTypeText',
    key: 'sellerTypeText',
  },
  {
    title: '状态',
    key: 'status',
  },
  {
    title: '操作',
    key: 'action',
  },
];

const fetchProducts = async () => {
  loading.value = true;
  try {
    const params = {
      page: pagination.current - 1,
      size: pagination.pageSize,
      keyword: queryParam.keyword,
    };
    
    // Admin can filter by sellerType
    if (userStore.isAdmin && activeTab.value) {
      params.sellerType = activeTab.value;
    }
    
    const res = await getMyProducts(params);
    products.value = res.data.content;
    pagination.total = res.data.totalElements;
  } catch (error) {
    message.error('获取商品列表失败');
  } finally {
    loading.value = false;
  }
};

const handleTabChange = (key) => {
  activeTab.value = key;
  pagination.current = 1;
  fetchProducts();
};

const handleTableChange = (pag) => {
  pagination.current = pag.current;
  pagination.pageSize = pag.pageSize;
  fetchProducts();
};

const handleSearch = () => {
  pagination.current = 1;
  fetchProducts();
};

const handleReset = () => {
  queryParam.keyword = '';
  handleSearch();
};

const handleDelete = async (id) => {
  try {
    await deleteProduct(id);
    message.success('删除成功');
    fetchProducts();
  } catch (error) {
    message.error('删除失败');
  }
};

const toggleStatus = async (record) => {
  try {
    // Assuming updateProduct can handle partial updates or we send the whole object with flipped status
    // For simplicity, let's assume specific endpoint or logic exists, but here we reuse update
    /* 
       Note: The backend updateProduct might expect a full DTO. 
       If so, we need to map record to request. 
       Let's assume standard behavior.
    */
    const newStatus = record.status === 1 ? 0 : 1;
    // We strictly need to follow API requirements. Assuming backend accepts ID and Request Body.
    // Creating a minimal request object if allowed, or full copy. 
    // Ideally we should have a specific updateStatus endpoint, but let's try full update.
    const request = {
      name: record.name,
      description: record.description,
      price: record.price,
      stock: record.stock,
      categoryId: record.categoryId,
      imageUrl: record.imageUrl,
      status: newStatus
    };
    
    await updateProduct(record.id, request);
    message.success('状态更新成功');
    fetchProducts();
  } catch (error) {
    message.error('更新状态失败');
  }
}

onMounted(() => {
  fetchProducts();
});
</script>
