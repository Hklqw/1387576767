<template>
  <div class="sales-statistics">
    <div class="page-header">
      <h2>销售统计</h2>
    </div>
    
    <!-- Date Range Filter -->
    <a-card class="filter-card">
      <a-form layout="inline">
        <a-form-item label="日期范围">
          <a-range-picker
            v-model:value="dateRange"
            @change="handleDateChange"
          />
        </a-form-item>
        <a-form-item>
          <a-space>
            <a-button @click="setQuickRange('week')">最近7天</a-button>
            <a-button @click="setQuickRange('month')">最近30天</a-button>
          </a-space>
        </a-form-item>
      </a-form>
    </a-card>
    
    <!-- Sales Trend Chart -->
    <a-card title="销售趋势" class="chart-card" :loading="loadingTrend">
      <v-chart :option="trendChartOption" style="height: 400px" autoresize />
    </a-card>
    
    <!-- Top Products -->
    <a-row :gutter="16">
      <a-col :xs="24" :lg="12">
        <a-card title="热销商品排行" class="chart-card" :loading="loadingTop">
          <v-chart :option="topProductsChartOption" style="height: 350px" autoresize />
        </a-card>
      </a-col>
      
      <a-col :xs="24" :lg="12">
        <a-card title="热销商品列表" class="chart-card" :loading="loadingTop">
          <a-table
            :columns="topColumns"
            :data-source="topProducts"
            :pagination="false"
            row-key="productId"
            size="small"
          >
            <template #bodyCell="{ column, record, index }">
              <template v-if="column.key === 'rank'">
                <a-tag :color="getRankColor(index)">{{ index + 1 }}</a-tag>
              </template>
              <template v-if="column.key === 'salesAmount'">
                ¥{{ record.salesAmount.toFixed(2) }}
              </template>
            </template>
          </a-table>
        </a-card>
      </a-col>
    </a-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getSalesTrend, getTopProducts } from '@/services/statistics'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { LineChart, BarChart } from 'echarts/charts'
import { GridComponent, TooltipComponent, LegendComponent } from 'echarts/components'
import dayjs from 'dayjs'

use([CanvasRenderer, LineChart, BarChart, GridComponent, TooltipComponent, LegendComponent])

const dateRange = ref([dayjs().subtract(30, 'day'), dayjs()])
const loadingTrend = ref(false)
const loadingTop = ref(false)
const salesTrend = ref([])
const topProducts = ref([])

const topColumns = [
  { title: '排名', key: 'rank', width: 60 },
  { title: '商品名称', dataIndex: 'productName', key: 'productName' },
  { title: '销量', dataIndex: 'salesCount', key: 'salesCount' },
  { title: '销售额', key: 'salesAmount' }
]

const trendChartOption = computed(() => ({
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
    { type: 'value', name: '销售额', position: 'left' },
    { type: 'value', name: '订单数', position: 'right' }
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

const topProductsChartOption = computed(() => ({
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
  xAxis: { type: 'value', name: '销量' },
  yAxis: {
    type: 'category',
    data: [...topProducts.value].reverse().map(item => item.productName)
  },
  series: [{
    type: 'bar',
    data: [...topProducts.value].reverse().map(item => item.salesCount),
    itemStyle: {
      color: {
        type: 'linear',
        x: 0, y: 0, x2: 1, y2: 0,
        colorStops: [
          { offset: 0, color: '#1890ff' },
          { offset: 1, color: '#52c41a' }
        ]
      }
    }
  }]
}))

function getRankColor(index) {
  const colors = ['gold', 'silver', '#cd7f32', 'blue', 'blue']
  return colors[index] || 'default'
}

function setQuickRange(type) {
  if (type === 'week') {
    dateRange.value = [dayjs().subtract(7, 'day'), dayjs()]
  } else if (type === 'month') {
    dateRange.value = [dayjs().subtract(30, 'day'), dayjs()]
  }
  loadData()
}

function handleDateChange() {
  loadData()
}

async function loadData() {
  const params = {
    startDate: dateRange.value[0]?.format('YYYY-MM-DD'),
    endDate: dateRange.value[1]?.format('YYYY-MM-DD')
  }
  
  loadingTrend.value = true
  loadingTop.value = true
  
  try {
    const [trendRes, topRes] = await Promise.all([
      getSalesTrend(params),
      getTopProducts({ ...params, limit: 10 })
    ])
    
    salesTrend.value = trendRes.data || []
    topProducts.value = topRes.data || []
  } catch (error) {
    console.error('Failed to load statistics:', error)
  } finally {
    loadingTrend.value = false
    loadingTop.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.sales-statistics {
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

.filter-card {
  margin-bottom: 16px;
  border-radius: 8px;
}

.chart-card {
  margin-bottom: 16px;
  border-radius: 8px;
}
</style>
