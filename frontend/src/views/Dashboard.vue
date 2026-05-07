<template>
  <div class="dashboard">
    <div class="page-header">
      <h2>仪表盘</h2>
      <p v-if="userStore.isAdmin">欢迎回来，管理员！以下是商城运营概览</p>
      <p v-else>欢迎回来，{{ userStore.username }}！</p>
    </div>
    
    <!-- Statistics Cards (Admin Only) -->
    <template v-if="userStore.isAdmin">
      <a-row :gutter="16" class="stat-row">
        <a-col :xs="24" :sm="12" :lg="6">
          <a-card class="stat-card">
            <a-statistic
              title="总用户数"
              :value="overview.totalUsers || 0"
              :value-style="{ color: '#1890ff' }"
            >
              <template #prefix>
                <UserOutlined />
              </template>
            </a-statistic>
          </a-card>
        </a-col>
        
        <a-col :xs="24" :sm="12" :lg="6">
          <a-card class="stat-card">
            <a-statistic
              title="商品总数"
              :value="overview.totalProducts || 0"
              :value-style="{ color: '#52c41a' }"
            >
              <template #prefix>
                <ShoppingOutlined />
              </template>
            </a-statistic>
          </a-card>
        </a-col>
        
        <a-col :xs="24" :sm="12" :lg="6">
          <a-card class="stat-card">
            <a-statistic
              title="订单总数"
              :value="overview.totalOrders || 0"
              :value-style="{ color: '#722ed1' }"
            >
              <template #prefix>
                <FileTextOutlined />
              </template>
            </a-statistic>
          </a-card>
        </a-col>
        
        <a-col :xs="24" :sm="12" :lg="6">
          <a-card class="stat-card">
            <a-statistic
              title="总销售额"
              :value="overview.totalSales || 0"
              :precision="2"
              prefix="¥"
              :value-style="{ color: '#fa8c16' }"
            />
          </a-card>
        </a-col>
      </a-row>
      
      <a-row :gutter="16" class="stat-row">
        <a-col :xs="24" :sm="12" :lg="6">
          <a-card class="stat-card">
            <a-statistic
              title="今日订单"
              :value="overview.todayOrders || 0"
              :value-style="{ color: '#1890ff' }"
            />
          </a-card>
        </a-col>
        
        <a-col :xs="24" :sm="12" :lg="6">
          <a-card class="stat-card">
            <a-statistic
              title="今日销售额"
              :value="overview.todaySales || 0"
              :precision="2"
              prefix="¥"
              :value-style="{ color: '#52c41a' }"
            />
          </a-card>
        </a-col>
        
        <a-col :xs="24" :sm="12" :lg="6">
          <a-card class="stat-card">
            <a-statistic
              title="待处理订单"
              :value="overview.pendingOrders || 0"
              :value-style="{ color: '#faad14' }"
            />
          </a-card>
        </a-col>
        
        <a-col :xs="24" :sm="12" :lg="6">
          <a-card class="stat-card">
            <a-statistic
              title="低库存商品"
              :value="overview.lowStockProducts || 0"
              :value-style="{ color: '#ff4d4f' }"
            />
          </a-card>
        </a-col>
      </a-row>
      
      <!-- Charts -->
      <a-row :gutter="16">
        <a-col :xs="24" :lg="16">
          <a-card title="销售趋势" class="chart-card">
            <v-chart :option="salesChartOption" style="height: 350px" autoresize />
          </a-card>
        </a-col>
        
        <a-col :xs="24" :lg="8">
          <a-card title="热销商品 TOP 5" class="chart-card">
            <a-list :data-source="topProducts" :loading="loadingTop">
              <template #renderItem="{ item, index }">
                <a-list-item>
                  <a-list-item-meta>
                    <template #avatar>
                      <a-avatar :style="{ backgroundColor: getAvatarColor(index) }">
                        {{ index + 1 }}
                      </a-avatar>
                    </template>
                    <template #title>{{ item.productName }}</template>
                    <template #description>
                      销量: {{ item.salesCount }} | 销售额: ¥{{ item.salesAmount.toFixed(2) }}
                    </template>
                  </a-list-item-meta>
                </a-list-item>
              </template>
              <template #emptyText>
                <a-empty description="暂无数据" />
              </template>
            </a-list>
          </a-card>
        </a-col>
      </a-row>
    </template>
    
    <!-- User Dashboard -->
    <template v-else>
      <a-row :gutter="16">
        <a-col :xs="24" :md="8">
          <a-card class="action-card" hoverable @click="$router.push('/products')">
            <ShoppingOutlined class="action-icon" />
            <h3>浏览商品</h3>
            <p>查看所有可购买的商品</p>
          </a-card>
        </a-col>
        
        <a-col :xs="24" :md="8">
          <a-card class="action-card" hoverable @click="$router.push('/cart')">
            <ShoppingCartOutlined class="action-icon" />
            <h3>购物车</h3>
            <p>查看购物车中的商品</p>
          </a-card>
        </a-col>
        
        <a-col :xs="24" :md="8">
          <a-card class="action-card" hoverable @click="$router.push('/orders')">
            <FileTextOutlined class="action-icon" />
            <h3>我的订单</h3>
            <p>查看历史订单记录</p>
          </a-card>
        </a-col>
      </a-row>
    </template>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useUserStore } from '@/store/user'
import { getDashboardOverview, getSalesTrend, getTopProducts } from '@/services/statistics'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { LineChart } from 'echarts/charts'
import { GridComponent, TooltipComponent, LegendComponent } from 'echarts/components'
import {
  UserOutlined,
  ShoppingOutlined,
  FileTextOutlined,
  ShoppingCartOutlined
} from '@ant-design/icons-vue'

use([CanvasRenderer, LineChart, GridComponent, TooltipComponent, LegendComponent])

const userStore = useUserStore()

const overview = reactive({
  totalUsers: 0,
  totalProducts: 0,
  totalOrders: 0,
  totalSales: 0,
  todayOrders: 0,
  todaySales: 0,
  pendingOrders: 0,
  lowStockProducts: 0
})

const salesTrend = ref([])
const topProducts = ref([])
const loadingTop = ref(false)

const salesChartOption = computed(() => ({
  tooltip: {
    trigger: 'axis'
  },
  legend: {
    data: ['销售额', '订单数']
  },
  grid: {
    left: '3%',
    right: '4%',
    bottom: '3%',
    containLabel: true
  },
  xAxis: {
    type: 'category',
    boundaryGap: false,
    data: salesTrend.value.map(item => item.date)
  },
  yAxis: [
    {
      type: 'value',
      name: '销售额',
      position: 'left'
    },
    {
      type: 'value',
      name: '订单数',
      position: 'right'
    }
  ],
  series: [
    {
      name: '销售额',
      type: 'line',
      smooth: true,
      data: salesTrend.value.map(item => item.salesAmount),
      itemStyle: { color: '#1890ff' },
      areaStyle: {
        color: {
          type: 'linear',
          x: 0, y: 0, x2: 0, y2: 1,
          colorStops: [
            { offset: 0, color: 'rgba(24, 144, 255, 0.3)' },
            { offset: 1, color: 'rgba(24, 144, 255, 0.05)' }
          ]
        }
      }
    },
    {
      name: '订单数',
      type: 'line',
      smooth: true,
      yAxisIndex: 1,
      data: salesTrend.value.map(item => item.salesCount),
      itemStyle: { color: '#52c41a' }
    }
  ]
}))

function getAvatarColor(index) {
  const colors = ['#1890ff', '#52c41a', '#722ed1', '#fa8c16', '#eb2f96']
  return colors[index] || colors[0]
}

onMounted(async () => {
  if (userStore.isAdmin) {
    try {
      const [overviewRes, trendRes, topRes] = await Promise.all([
        getDashboardOverview(),
        getSalesTrend(),
        getTopProducts({ limit: 5 })
      ])
      
      Object.assign(overview, overviewRes.data)
      salesTrend.value = trendRes.data || []
      topProducts.value = topRes.data || []
    } catch (error) {
      console.error('Failed to load dashboard data:', error)
    }
  }
})
</script>

<style scoped>
.dashboard {
  padding: 0;
}

.page-header {
  margin-bottom: 24px;
}

.page-header h2 {
  margin: 0 0 8px;
  font-size: 24px;
  font-weight: 600;
}

.page-header p {
  margin: 0;
  color: rgba(0, 0, 0, 0.45);
}

.stat-row {
  margin-bottom: 16px;
}

.stat-card {
  border-radius: 8px;
}

.stat-card :deep(.ant-statistic-title) {
  font-size: 14px;
  color: rgba(0, 0, 0, 0.45);
}

.chart-card {
  margin-bottom: 16px;
  border-radius: 8px;
}

.action-card {
  text-align: center;
  padding: 24px;
  margin-bottom: 16px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.action-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  transform: translateY(-2px);
}

.action-icon {
  font-size: 48px;
  color: #1890ff;
  margin-bottom: 16px;
}

.action-card h3 {
  margin: 0 0 8px;
  font-size: 18px;
}

.action-card p {
  margin: 0;
  color: rgba(0, 0, 0, 0.45);
}
</style>
