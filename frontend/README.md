# 在线商城前端

基于 Vue 3 + Ant Design Vue 的在线商城管理系统前端。

## 技术栈

- **框架**: Vue 3 + Composition API
- **UI 组件**: Ant Design Vue 4.x
- **状态管理**: Pinia
- **路由**: Vue Router 4
- **HTTP 客户端**: Axios
- **图表**: ECharts + vue-echarts
- **构建工具**: Vite

## 环境要求

- Node.js 18+
- npm 或 yarn

## 快速开始

### 1. 安装依赖

```bash
npm install
```

### 2. 启动开发服务器

```bash
npm run dev
```

应用将在 http://localhost:3000 启动。

### 3. 构建生产版本

```bash
npm run build
```

## 项目结构

```
src/
├── assets/          # 静态资源
│   └── styles/      # 全局样式
├── components/      # 公共组件
├── layouts/         # 布局组件
│   └── BasicLayout.vue
├── views/           # 页面视图
│   ├── Login.vue
│   ├── Register.vue
│   ├── Dashboard.vue
│   ├── product/     # 商品管理
│   ├── category/    # 分类管理
│   ├── order/       # 订单管理
│   ├── user/        # 用户管理
│   ├── inventory/   # 库存管理
│   ├── statistics/  # 销售统计
│   └── cart/        # 购物车
├── router/          # 路由配置
├── store/           # Pinia 状态管理
├── services/        # API 服务封装
├── utils/           # 工具函数
├── App.vue
└── main.js
```

## 功能模块

### 认证模块
- 用户登录
- 用户注册

### 仪表盘
- 销售数据概览（管理员）
- 快捷操作入口（普通用户）
- 销售趋势图表
- 热销商品排行

### 商品管理
- 商品列表（分页、搜索、筛选）
- 商品新增/编辑
- 添加到购物车

### 分类管理（管理员）
- 分类列表
- 分类新增/编辑/删除

### 订单管理
- 订单列表（分页、状态筛选）
- 订单详情
- 订单支付/取消/完成

### 用户管理（管理员）
- 用户列表
- 用户信息编辑
- 角色设置

### 库存管理（管理员）
- 低库存预警
- 库存调整

### 销售统计（管理员）
- 销售趋势图表
- 热销商品排行
- 日期范围筛选

### 购物车
- 购物车列表
- 数量修改
- 批量结算

## 权限控制

- **路由守卫**: 未登录用户自动跳转到登录页
- **管理员权限**: 部分页面和功能仅管理员可见
- **菜单权限**: 根据用户角色动态显示菜单

## 配置说明

### API 代理

开发环境下，API 请求会被代理到后端服务（默认 http://localhost:8080）。

配置文件：`vite.config.js`

```javascript
server: {
  port: 3000,
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true
    }
  }
}
```

### 主题配置

可以在 `vite.config.js` 中修改 Ant Design Vue 主题色：

```javascript
css: {
  preprocessorOptions: {
    less: {
      modifyVars: {
        'primary-color': '#1890ff'
      }
    }
  }
}
```
