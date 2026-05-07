import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
    {
        path: '/login',
        name: 'Login',
        component: () => import('@/views/Login.vue'),
        meta: { title: '登录', guest: true }
    },
    {
        path: '/register',
        name: 'Register',
        component: () => import('@/views/Register.vue'),
        meta: { title: '注册', guest: true }
    },
    // 商城前台 - 使用 ShopLayout
    {
        path: '/',
        component: () => import('@/layouts/ShopLayout.vue'),
        children: [
            {
                path: '',
                name: 'Home',
                component: () => import('@/views/Home.vue'),
                meta: { title: '首页' }
            },
            {
                path: 'products',
                name: 'Products',
                component: () => import('@/views/product/ProductList.vue'),
                meta: { title: '商品列表' }
            },
            {
                path: 'products/:id',
                name: 'ProductDetail',
                component: () => import('@/views/product/ProductDetail.vue'),
                meta: { title: '商品详情' }
            },
            {
                path: 'cart',
                name: 'Cart',
                component: () => import('@/views/cart/CartList.vue'),
                meta: { title: '购物车', requiresAuth: true }
            },
            {
                path: 'orders',
                name: 'Orders',
                component: () => import('@/views/order/OrderList.vue'),
                meta: { title: '我的订单', requiresAuth: true }
            },
            {
                path: 'messages',
                name: 'Messages',
                component: () => import('@/views/Messages.vue'),
                meta: { title: '消息中心', requiresAuth: true }
            },
            {
                path: 'orders/:id',
                name: 'OrderDetail',
                component: () => import('@/views/order/OrderDetail.vue'),
                meta: { title: '订单详情', requiresAuth: true }
            },
            {
                path: 'profile',
                name: 'Profile',
                component: () => import('@/views/Profile.vue'),
                meta: { title: '个人中心', requiresAuth: true }
            },
            {
                path: 'page/:pageId',
                name: 'StaticPage',
                component: () => import('@/views/StaticPage.vue'),
                meta: { title: '关于我们' }
            }
        ]
    },
    // 管理后台 - 使用 AdminLayout
    {
        path: '/admin',
        component: () => import('@/layouts/AdminLayout.vue'),
        redirect: '/admin/dashboard',
        meta: { requiresAuth: true, requiresAdmin: true },
        children: [
            {
                path: 'dashboard',
                name: 'AdminDashboard',
                component: () => import('@/views/admin/AdminStats.vue'),
                meta: { title: '管理控制台' }
            },
            {
                path: 'products',
                name: 'AdminProducts',
                component: () => import('@/views/admin/ProductManage.vue'),
                meta: { title: '商品管理' }
            },
            {
                path: 'products/create',
                name: 'ProductCreate',
                component: () => import('@/views/product/ProductForm.vue'), // Keep using ProductForm for create/edit for now, or move it to admin
                meta: { title: '发布商品' }
            },
            {
                path: 'products/:id/edit',
                name: 'ProductEdit',
                component: () => import('@/views/product/ProductForm.vue'),
                meta: { title: '编辑商品' }
            },
            {
                path: 'categories',
                name: 'Categories',
                component: () => import('@/views/admin/CategoryManage.vue'),
                meta: { title: '分类管理' }
            },
            {
                path: 'orders',
                name: 'AdminOrders',
                component: () => import('@/views/admin/OrderManage.vue'),
                meta: { title: '订单管理' }
            },
            {
                path: 'users',
                name: 'Users',
                component: () => import('@/views/admin/UserManage.vue'),
                meta: { title: '用户管理' }
            },
            {
                path: 'inventory',
                name: 'Inventory',
                component: () => import('@/views/admin/InventoryManage.vue'),
                meta: { title: '库存管理' }
            },
            {
                path: 'cart-monitor',
                name: 'CartMonitor',
                component: () => import('@/views/admin/CartManage.vue'),
                meta: { title: '购物车监控' }
            },
            {
                path: 'statistics',
                name: 'Statistics',
                component: () => import('@/views/admin/AdminStats.vue'),
                meta: { title: '销售统计' }
            }
        ]
    },
    {
        path: '/:pathMatch(.*)*',
        name: 'NotFound',
        component: () => import('@/views/NotFound.vue'),
        meta: { title: '页面未找到' }
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

router.beforeEach((to, from, next) => {
    // Update page title
    document.title = to.meta.title ? `${to.meta.title} - 淘乐购` : '淘乐购 - 在线商城'

    const userStore = useUserStore()

    // Check authentication
    if (to.meta.requiresAuth && !userStore.isLoggedIn) {
        next({ name: 'Login', query: { redirect: to.fullPath } })
        return
    }

    // Check admin permission
    // Check admin/merchant permission
    if (to.meta.requiresAdmin && !userStore.hasDashboardAccess) {
        next({ name: 'Home' })
        return
    }

    // Redirect logged in users away from guest pages
    if (to.meta.guest && userStore.isLoggedIn) {
        next({ name: 'Home' })
        return
    }

    next()
})

export default router
