<template>
  <a-layout class="admin-layout">
    <a-layout-sider v-model:collapsed="collapsed" :trigger="null" collapsible theme="dark" width="250">
      <div class="logo">
        <img src="https://gw.alipayobjects.com/zos/rmsportal/KDpgvguMpGfqaHPjicRK.svg" alt="logo" />
        <span v-if="!collapsed">商家中心</span>
      </div>
      <a-menu v-model:selectedKeys="selectedKeys" theme="dark" mode="inline">
        <a-menu-item key="/admin/dashboard" @click="$router.push('/admin/dashboard')">
          <dashboard-outlined />
          <span>控制台</span>
        </a-menu-item>
        
        <a-sub-menu key="products">
          <template #title>
            <span>
              <shopping-outlined />
              <span>商品管理</span>
            </span>
          </template>
          <a-menu-item key="/admin/products" @click="$router.push('/admin/products')">商品列表</a-menu-item>
          <a-menu-item key="/admin/products/create" @click="$router.push('/admin/products/create')">发布商品</a-menu-item>
          <a-menu-item key="/admin/categories" @click="$router.push('/admin/categories')">分类管理</a-menu-item>
          <a-menu-item key="/admin/inventory" @click="$router.push('/admin/inventory')">库存管理</a-menu-item>
        </a-sub-menu>

        <a-menu-item key="/admin/orders" @click="$router.push('/admin/orders')">
          <file-text-outlined />
          <span>订单管理</span>
        </a-menu-item>

        <a-menu-item key="/admin/users" @click="$router.push('/admin/users')" v-if="userStore.isAdmin">
          <user-outlined />
          <span>用户管理</span>
        </a-menu-item>
        
        <a-menu-item key="/admin/cart-monitor" @click="$router.push('/admin/cart-monitor')">
          <shopping-cart-outlined />
          <span>购物车监控</span>
        </a-menu-item>

        <a-menu-item key="/admin/statistics" @click="$router.push('/admin/statistics')">
          <bar-chart-outlined />
          <span>销售统计</span>
        </a-menu-item>
      </a-menu>
    </a-layout-sider>
    <a-layout>
      <a-layout-header style="background: #fff; padding: 0 24px; display: flex; align-items: center; justify-content: space-between;">
        <div class="header-left">
          <menu-unfold-outlined
            v-if="collapsed"
            class="trigger"
            @click="() => (collapsed = !collapsed)"
          />
          <menu-fold-outlined v-else class="trigger" @click="() => (collapsed = !collapsed)" />
          
          <a-breadcrumb style="margin-left: 24px">
            <a-breadcrumb-item>商家中心</a-breadcrumb-item>
            <a-breadcrumb-item>{{ $route.meta.title }}</a-breadcrumb-item>
          </a-breadcrumb>
        </div>
        
        <div class="header-right">
           <a-dropdown>
            <span class="avatar-container">
              <a-avatar style="background-color: #87d068">
                <template #icon><UserOutlined /></template>
              </a-avatar>
              <span style="margin-left: 8px">{{ userStore.username }}</span>
            </span>
            <template #overlay>
              <a-menu>
                <a-menu-item @click="$router.push('/')">返回前台</a-menu-item>
                <a-menu-divider />
                <a-menu-item @click="handleLogout">退出登录</a-menu-item>
              </a-menu>
            </template>
          </a-dropdown>
        </div>
      </a-layout-header>
      <a-layout-content style="margin: 24px 16px; padding: 24px; background: #fff; min-height: 280px">
        <router-view />
      </a-layout-content>
      <a-layout-footer style="text-align: center">
        For Online Mall Merchant System ©2024
      </a-layout-footer>
    </a-layout>
  </a-layout>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useUserStore } from '@/store/user';
import {
  UserOutlined,
  VideoCameraOutlined,
  UploadOutlined,
  MenuUnfoldOutlined,
  MenuFoldOutlined,
  DashboardOutlined,
  ShoppingOutlined,
  FileTextOutlined,
  ShoppingCartOutlined,
  BarChartOutlined,
} from '@ant-design/icons-vue';

const collapsed = ref(false);
const selectedKeys = ref(['/admin/dashboard']);
const route = useRoute();
const router = useRouter();
const userStore = useUserStore();

watch(
  () => route.path,
  (val) => {
    selectedKeys.value = [val];
  },
  { immediate: true }
);

const handleLogout = () => {
  userStore.logout();
  router.push('/login');
};
</script>

<style scoped>
.admin-layout {
  min-height: 100vh;
}
.trigger {
  font-size: 18px;
  line-height: 64px;
  padding: 0 24px;
  cursor: pointer;
  transition: color 0.3s;
}
.trigger:hover {
  color: #1890ff;
}
.logo {
  height: 32px;
  background: rgba(255, 255, 255, 0.2);
  margin: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 16px;
  font-weight: bold;
  overflow: hidden;
}
.logo img {
  height: 24px;
  margin-right: 8px;
}
.avatar-container {
  display: flex;
  align-items: center;
  cursor: pointer;
}
.header-right {
  margin-right: 24px;
}
</style>
