import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import { getStoredUser, getToken } from '../store/session'

/**
 * 路由表：
 * - /            商城首页
 * - /products    商品列表 / 搜索结果
 * - /product/:id 商品详情
 * - /cart        购物车（需消费者登录）
 * - /checkout    确认订单
 * - /orders      我的订单
 * - /favorites   收藏夹
 * - /profile     个人中心
 * - /login /register 认证页
 * - /merchant /admin 商家与平台控制台
 */
const routes: RouteRecordRaw[] = [
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/shop/Home.vue'),
    meta: { shop: true },
  },
  {
    path: '/products',
    name: 'Products',
    component: () => import('../views/shop/Products.vue'),
    meta: { shop: true },
  },
  {
    path: '/product/:id',
    name: 'ProductDetail',
    component: () => import('../views/shop/ProductDetail.vue'),
    meta: { shop: true },
  },
  {
    path: '/cart',
    name: 'Cart',
    component: () => import('../views/shop/Cart.vue'),
    meta: { shop: true, requiresAuth: true, roles: ['consumer'] },
  },
  {
    path: '/checkout',
    name: 'Checkout',
    component: () => import('../views/shop/Checkout.vue'),
    meta: { shop: true, requiresAuth: true, roles: ['consumer'] },
  },
  {
    path: '/orders',
    name: 'Orders',
    component: () => import('../views/shop/Orders.vue'),
    meta: { shop: true, requiresAuth: true, roles: ['consumer'] },
  },
  {
    path: '/favorites',
    name: 'Favorites',
    component: () => import('../views/shop/Favorites.vue'),
    meta: { shop: true, requiresAuth: true, roles: ['consumer'] },
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('../views/shop/Profile.vue'),
    meta: { shop: true, requiresAuth: true },
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/auth/Login.vue'),
    meta: { auth: true },
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/auth/Register.vue'),
    meta: { auth: true },
  },
  {
    path: '/forgot-password',
    name: 'ForgotPassword',
    component: () => import('../views/auth/ForgotPassword.vue'),
    meta: { auth: true },
  },
  {
    path: '/merchant',
    name: 'MerchantConsole',
    component: () => import('../views/merchant/Dashboard.vue'),
    meta: { requiresAuth: true, roles: ['merchant'] },
  },
  {
    path: '/admin',
    name: 'AdminConsole',
    component: () => import('../views/admin/Dashboard.vue'),
    meta: { requiresAuth: true, roles: ['admin'] },
  },
  // 兼容旧地址
  { path: '/consumer', redirect: '/' },
  { path: '/consumer/checkout', redirect: '/checkout' },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('../views/NotFound.vue'),
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

/** 全局前置守卫：登录校验 + 角色校验 */
router.beforeEach((to) => {
  const token = getToken()
  const role = getStoredUser()?.role || ''

  if (to.meta.requiresAuth && !token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  const allowedRoles = to.meta.roles as string[] | undefined
  if (allowedRoles && role && !allowedRoles.includes(role)) {
    // 角色不匹配时回到自己有权访问的地方，避免误入他人控制台
    return { path: role === 'admin' ? '/admin' : role === 'merchant' ? '/merchant' : '/' }
  }
  return true
})

export default router
