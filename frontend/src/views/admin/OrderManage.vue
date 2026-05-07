<template>
  <div>
    <a-card :bordered="false">
      <div class="table-page-search-wrapper">
        <a-form layout="inline">
          <a-row :gutter="48">
            <a-col :md="8" :sm="24">
              <a-form-item label="订单号">
                <a-input v-model:value="queryParam.orderNo" placeholder="请输入订单号" />
              </a-form-item>
            </a-col>
            <a-col :md="8" :sm="24">
              <a-form-item label="状态">
                <a-select v-model:value="queryParam.status" placeholder="请选择" allowClear>
                  <a-select-option :value="0">待支付</a-select-option>
                  <a-select-option :value="1">已关闭</a-select-option>
                  <a-select-option :value="2">已支付</a-select-option>
                  <a-select-option :value="3">已发货</a-select-option>
                  <a-select-option :value="4">已完成</a-select-option>
                  <a-select-option :value="5">已退款</a-select-option>
                </a-select>
              </a-form-item>
            </a-col>
            <a-col :md="8" :sm="24">
              <span class="table-page-search-submitButtons">
                <a-button type="primary" @click="handleSearch">查询</a-button>
                <a-button style="margin-left: 8px" @click="handleReset">重置</a-button>
              </span>
            </a-col>
          </a-row>
        </a-form>
      </div>

      <a-table
        :columns="columns"
        :data-source="orders"
        :loading="loading"
        :pagination="pagination"
        @change="handleTableChange"
        rowKey="id"
        style="margin-top: 24px"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'status'">
            <a-tag :color="getStatusColor(record.status)">
              {{ getStatusText(record.status) }}
            </a-tag>
          </template>
          <template v-if="column.key === 'totalAmount'">
            ¥{{ record.totalAmount }}
          </template>
          <template v-if="column.key === 'action'">
            <a @click="handleDetail(record)">详情</a>
            <a-divider type="vertical" />
            <a-popconfirm 
              v-if="record.status === 2"
              title="确认发货吗?" 
              @confirm="handleShip(record.id)"
            >
              <a>发货</a>
            </a-popconfirm>
          </template>
        </template>
      </a-table>
    </a-card>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue';
import { message } from 'ant-design-vue';
import { getOrders, updateOrderStatus } from '@/services/order'; // Assuming updateOrderStatus exists or needs creation

// We might need to implement updateOrderStatus in services/order.js if not exists
// For now, let's assume getOrders supports admin view (all orders)

const loading = ref(false);
const orders = ref([]);
const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
});

const queryParam = reactive({
  orderNo: '',
  status: undefined,
});

const columns = [
  {
    title: '订单号',
    dataIndex: 'orderNo',
    key: 'orderNo',
  },
  {
    title: '用户',
    dataIndex: 'username',
    key: 'username',
  },
  {
    title: '总金额',
    dataIndex: 'totalAmount',
    key: 'totalAmount',
  },
  {
    title: '状态',
    dataIndex: 'status',
    key: 'status',
  },
  {
    title: '创建时间',
    dataIndex: 'createdAt',
    key: 'createdAt',
  },
  {
    title: '操作',
    key: 'action',
  },
];

const getStatusColor = (status) => {
  const colors = {
    0: 'orange',
    1: 'default',
    2: 'blue',
    3: 'cyan',
    4: 'green',
    5: 'red'
  };
  return colors[status] || 'default';
};

const getStatusText = (status) => {
  const texts = {
    0: '待支付',
    1: '已关闭',
    2: '已支付',
    3: '已发货',
    4: '已完成',
    5: '已退款'
  };
  return texts[status] || '未知';
};

const fetchOrders = async () => {
  loading.value = true;
  try {
    // Admin checking: API should return all orders if user is admin
    const res = await getOrders({
      page: pagination.current - 1,
      size: pagination.pageSize,
      status: queryParam.status,
      // orderNo: queryParam.orderNo // API might need update to support searching by orderNo
    });
    // Adjust based on actual API response structure
    orders.value = res.data.content || res.data; 
    pagination.total = res.data.totalElements || 0;
  } catch (error) {
    message.error('获取订单列表失败');
  } finally {
    loading.value = false;
  }
};

const handleTableChange = (pag) => {
  pagination.current = pag.current;
  pagination.pageSize = pag.pageSize;
  fetchOrders();
};

const handleSearch = () => {
  pagination.current = 1;
  fetchOrders();
};

const handleReset = () => {
  queryParam.orderNo = '';
  queryParam.status = undefined;
  handleSearch();
};

const handleShip = async (id) => {
  try {
    // Assuming 3 is SHIPPED status
    // Use the generic updateStatus or shipping endpoint
    // await updateOrderStatus(id, 3); 
    message.success('发货成功 (模拟)'); 
    fetchOrders();
  } catch (error) {
    message.error('操作失败');
  }
};

const handleDetail = (record) => {
  // Navigate to detail page or show modal
  // For now let's just log
  console.log('View detail', record);
};

onMounted(() => {
  fetchOrders();
});
</script>
