<template>
  <header class="site-header">
    <div class="topline">
      <div class="container topline-inner">
        <span class="promo">
          <i class="live-dot" />
          BIRD MALL // ONLINE
          <span class="slash">/</span>
          <span class="promo-extra">全场满 99 元包邮 · 48 小时内发货</span>
        </span>
        <div class="topline-right">
          <button
            class="theme-switch"
            type="button"
            :aria-label="theme === 'dark' ? '切换到亮色模式' : '切换到暗色模式'"
            @click="toggleTheme"
          >
            <svg v-if="theme === 'dark'" viewBox="0 0 24 24" width="11" height="11" fill="none" stroke="currentColor" stroke-width="1.8">
              <path d="M21 12.8A9 9 0 1 1 11.2 3a7 7 0 0 0 9.8 9.8Z" />
            </svg>
            <svg v-else viewBox="0 0 24 24" width="11" height="11" fill="none" stroke="currentColor" stroke-width="1.8">
              <circle cx="12" cy="12" r="4" />
              <path d="M12 2v2M12 20v2M2 12h2M20 12h2M4.9 4.9l1.4 1.4M17.7 17.7l1.4 1.4M19.1 4.9l-1.4 1.4M6.3 17.7l-1.4 1.4" />
            </svg>
            <span>{{ theme === 'dark' ? 'DARK' : 'LIGHT' }}</span>
          </button>
          <div class="topline-links">
            <template v-if="role === 'consumer' || !role">
              <router-link to="/orders">我的订单</router-link>
              <span class="dot">·</span>
              <router-link to="/favorites">我的收藏</router-link>
            </template>
            <template v-else>
              <router-link :to="role === 'merchant' ? '/merchant' : '/admin'">
                {{ role === 'merchant' ? '商家工作台' : '平台后台' }}
              </router-link>
              <span class="dot">·</span>
              <router-link to="/">返回商城</router-link>
            </template>
            <span class="dot">·</span>
            <a href="#service">售后服务</a>
          </div>
        </div>
      </div>
    </div>

    <div class="container header-main">
      <router-link to="/" class="brand" aria-label="小鸟购物系统首页">
        <span class="brand-mark">鸟</span>
        <span class="brand-text">
          <strong>小鸟购物系统</strong>
          <small>BIRD MALL</small>
        </span>
      </router-link>

      <nav class="nav">
        <router-link
          v-for="item in navItems"
          :key="item.path"
          :to="item.path"
          :class="{ active: isNavActive(item.path) }"
        >
          {{ item.label }}
        </router-link>
      </nav>

      <div class="search">
        <svg viewBox="0 0 24 24" class="search-icon" aria-hidden="true">
          <circle cx="11" cy="11" r="7" fill="none" stroke="currentColor" stroke-width="1.8" />
          <path d="M16.5 16.5 21 21" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" />
        </svg>
        <input
          v-model="keyword"
          type="search"
          placeholder="搜索商品，如「小米」「手机」"
          aria-label="搜索商品"
          @keyup.enter="doSearch"
        />
        <button class="search-btn" type="button" @click="doSearch">搜索</button>
      </div>

      <div class="actions">
        <router-link v-if="role === 'consumer'" to="/cart" class="cart-link" aria-label="购物车">
          <svg viewBox="0 0 24 24" aria-hidden="true">
            <path
              d="M4 5h2l2.2 10.2a2 2 0 0 0 2 1.6h6.9a2 2 0 0 0 2-1.6L21 8H7"
              fill="none"
              stroke="currentColor"
              stroke-width="1.7"
              stroke-linecap="round"
              stroke-linejoin="round"
            />
            <circle cx="10" cy="20" r="1.4" fill="currentColor" />
            <circle cx="18" cy="20" r="1.4" fill="currentColor" />
          </svg>
          <span v-if="cartCount > 0" class="badge">{{ cartCount > 99 ? '99+' : cartCount }}</span>
        </router-link>

        <template v-if="isLoggedIn">
          <div class="user" @mouseenter="showMenu = true" @mouseleave="showMenu = false">
            <button class="user-btn" type="button" @click="showMenu = !showMenu">
              <img v-if="avatar" :src="avatar" alt="头像" class="avatar" />
              <span v-else class="avatar avatar-fallback">{{ displayName.slice(0, 1) }}</span>
              <span class="username">{{ displayName }}</span>
            </button>
            <transition name="menu">
              <div v-if="showMenu" class="menu">
                <router-link to="/profile" class="menu-item">个人中心</router-link>
                <router-link to="/orders" class="menu-item">我的订单</router-link>
                <router-link v-if="role === 'merchant'" to="/merchant" class="menu-item">商家工作台</router-link>
                <router-link v-if="role === 'admin'" to="/admin" class="menu-item">平台后台</router-link>
                <button class="menu-item danger" type="button" @click="logout">退出登录</button>
              </div>
            </transition>
          </div>
        </template>
        <template v-else>
          <router-link to="/login" class="btn btn-sm btn-outline">登录</router-link>
          <router-link to="/register" class="btn btn-sm btn-primary">注册</router-link>
        </template>
      </div>
    </div>
  </header>
</template>

<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { cartApi } from '../../api/shop'
import { authApi } from '../../api/shop'
import { avatar, cartCount, clearSession, displayName, isLoggedIn, role } from '../../store/session'
import { theme, toggleTheme } from '../../store/theme'

/**
 * 商城顶部导航：
 * - 顶部状态条 + 主导航 + 搜索框 + 购物车角标 + 用户菜单；
 * - 购物车数量在路由切换、以及页面派发 cart-updated 事件时刷新。
 */
const route = useRoute()
const router = useRouter()
const keyword = ref('')
const showMenu = ref(false)

const isActive = (path: string) => (path === '/' ? route.path === '/' : route.path.startsWith(path))

/** 不同角色共用同一套顶栏，只切换任务栏入口 */
const navItems = computed(() => {
  if (role.value === 'merchant') {
    return [
      { path: '/', label: '首页' },
      { path: '/products', label: '全部商品' },
      { path: '/merchant', label: '商家工作台' },
    ]
  }
  if (role.value === 'admin') {
    return [
      { path: '/', label: '首页' },
      { path: '/products', label: '全部商品' },
      { path: '/admin', label: '平台后台' },
    ]
  }
  return [
    { path: '/', label: '首页' },
    { path: '/products', label: '全部商品' },
    { path: '/orders', label: '我的订单' },
    { path: '/favorites', label: '收藏' },
  ]
})

const isNavActive = (path: string) => isActive(path)

function doSearch() {
  router.push({ path: '/products', query: keyword.value.trim() ? { keyword: keyword.value.trim() } : {} })
}

async function refreshCart() {
  if (!isLoggedIn.value || role.value !== 'consumer') {
    cartCount.value = 0
    return
  }
  try {
    const data = await cartApi.count()
    cartCount.value = data.count
  } catch {
    cartCount.value = 0
  }
}

async function logout() {
  try {
    await authApi.logout()
  } catch {
    /* 无状态 JWT：服务端失败也不影响本地退出 */
  }
  try {
    await ElMessageBox.confirm('确认退出当前账号吗？', '退出登录', {
      confirmButtonText: '退出',
      cancelButtonText: '再逛逛',
      type: 'warning',
    })
  } catch {
    return
  }
  clearSession()
  showMenu.value = false
  router.push('/login')
}

const handleCartEvent = () => refreshCart()

onMounted(() => {
  refreshCart()
  window.addEventListener('cart-updated', handleCartEvent)
})
onBeforeUnmount(() => window.removeEventListener('cart-updated', handleCartEvent))
watch(() => route.fullPath, refreshCart)
</script>

<style scoped>
.site-header {
  position: sticky;
  top: 0;
  z-index: 50;
  background: rgba(5, 7, 11, 0.74);
  backdrop-filter: saturate(140%) blur(20px);
  -webkit-backdrop-filter: saturate(140%) blur(20px);
  border-bottom: 1px solid var(--line);
}

.topline {
  border-bottom: 1px solid rgba(255, 255, 255, 0.055);
  color: var(--ink-3);
  font-family: var(--font-mono);
  font-size: 9px;
  letter-spacing: 0.14em;
  text-transform: uppercase;
}

.topline-inner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 32px;
}

.promo {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.live-dot {
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: #cfe6ff;
  box-shadow: 0 0 10px rgba(160, 210, 255, 0.9);
  animation: live 2.4s ease-in-out infinite;
}

@keyframes live {
  0%,
  100% {
    opacity: 0.45;
    transform: scale(0.9);
  }
  50% {
    opacity: 1;
    transform: scale(1);
  }
}

.slash {
  opacity: 0.35;
}

.topline-links {
  display: flex;
  align-items: center;
  gap: 8px;
  white-space: nowrap;
}

.topline-right {
  display: flex;
  align-items: center;
  gap: 14px;
  flex-shrink: 0;
}

.theme-switch {
  height: 24px;
  padding: 0 8px;
  display: inline-flex;
  align-items: center;
  gap: 5px;
  border: 1px solid var(--line);
  border-radius: 999px;
  background: transparent;
  color: var(--ink-2);
  font-family: var(--font-mono);
  font-size: 8px;
  letter-spacing: 0.12em;
  cursor: pointer;
  flex-shrink: 0;
  transition: background 0.2s ease, border-color 0.2s ease, color 0.2s ease;
}

.theme-switch:hover {
  border-color: var(--line-strong);
  background: rgba(255, 255, 255, 0.06);
  color: var(--ink);
}

.topline-links a:hover {
  color: var(--ink);
}

.dot {
  opacity: 0.35;
}

.header-main {
  display: flex;
  align-items: center;
  gap: 26px;
  height: var(--header-height);
}

.brand {
  display: flex;
  align-items: center;
  gap: 11px;
  flex-shrink: 0;
}

.brand-mark {
  width: 38px;
  height: 38px;
  display: grid;
  place-items: center;
  border-radius: 10px;
  border: 1px solid var(--line-strong);
  background: rgba(255, 255, 255, 0.04);
  color: #fff;
  font-family: 'Songti SC', 'Noto Serif SC', serif;
  font-size: 19px;
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.1);
}

.brand-text {
  display: flex;
  flex-direction: column;
  line-height: 1.05;
}

.brand-text strong {
  font-size: 18px;
  font-weight: 500;
  letter-spacing: 0.12em;
}

.brand-text small {
  margin-top: 4px;
  font-family: var(--font-mono);
  font-size: 8px;
  letter-spacing: 0.24em;
  color: var(--ink-3);
}

.nav {
  display: flex;
  align-items: center;
  gap: 24px;
  font-size: 13px;
  color: var(--ink-2);
}

.nav a {
  position: relative;
  padding: 6px 0;
  transition: color 0.2s ease;
}

.nav a::after {
  content: '';
  position: absolute;
  left: 0;
  right: 0;
  bottom: -3px;
  height: 1px;
  background: #fff;
  box-shadow: 0 0 12px rgba(160, 210, 255, 0.8);
  transform: scaleX(0);
  transform-origin: left;
  transition: transform 0.22s ease;
}

.nav a:hover,
.nav a.active {
  color: var(--ink);
}

.nav a.active::after {
  transform: scaleX(1);
}

.search {
  flex: 1;
  min-width: 200px;
  max-width: 430px;
  margin-left: auto;
  display: flex;
  align-items: center;
  gap: 8px;
  height: 42px;
  padding: 0 5px 0 15px;
  border: 1px solid var(--line);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.04);
  transition: border-color 0.2s ease, box-shadow 0.2s ease, background 0.2s ease;
}

.search:focus-within {
  border-color: rgba(169, 210, 255, 0.6);
  background: rgba(255, 255, 255, 0.06);
  box-shadow: 0 0 0 4px rgba(90, 150, 255, 0.1);
}

.search-icon {
  width: 17px;
  height: 17px;
  color: var(--ink-3);
  flex-shrink: 0;
}

.search input {
  flex: 1;
  min-width: 0;
  border: 0;
  outline: none;
  background: transparent;
  color: var(--ink);
  font-size: 13px;
}

.search input::placeholder {
  color: var(--ink-4);
}

.search-btn {
  height: 32px;
  padding: 0 17px;
  border: 0;
  border-radius: 999px;
  background: #fff;
  color: #05070b;
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: background 0.2s ease, transform 0.2s ease;
}

.search-btn:hover {
  background: #e0edff;
  transform: translateY(-1px);
}

.actions {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
}

.cart-link {
  position: relative;
  width: 42px;
  height: 42px;
  display: grid;
  place-items: center;
  border-radius: 50%;
  color: var(--ink);
  transition: background 0.2s ease;
}

.cart-link:hover {
  background: rgba(255, 255, 255, 0.06);
}

.cart-link svg {
  width: 21px;
  height: 21px;
}

.badge {
  position: absolute;
  top: 2px;
  right: 0;
  min-width: 17px;
  height: 17px;
  padding: 0 4px;
  border-radius: 99px;
  background: #a9d2ff;
  color: #05070b;
  font-family: var(--font-mono);
  font-size: 9px;
  line-height: 17px;
  text-align: center;
  border: 2px solid #05070b;
}

.user {
  position: relative;
}

.user-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  height: 42px;
  padding: 0 12px 0 4px;
  border: 1px solid transparent;
  border-radius: 999px;
  background: transparent;
  cursor: pointer;
  transition: background 0.2s ease, border-color 0.2s ease;
}

.user-btn:hover {
  background: rgba(255, 255, 255, 0.05);
  border-color: var(--line);
}

.avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
  background: rgba(255, 255, 255, 0.08);
}

.avatar-fallback {
  display: grid;
  place-items: center;
  background: linear-gradient(135deg, rgba(169, 210, 255, 0.35), rgba(74, 136, 255, 0.2));
  color: #eaf5ff;
  font-size: 13px;
  font-weight: 600;
}

.username {
  max-width: 90px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-size: 12px;
  color: var(--ink-2);
}

.menu {
  position: absolute;
  right: 0;
  top: calc(100% + 8px);
  width: 172px;
  padding: 8px;
  border-radius: 16px;
  background: rgba(9, 14, 22, 0.96);
  border: 1px solid var(--line);
  box-shadow: var(--shadow-md);
  backdrop-filter: blur(20px);
  display: flex;
  flex-direction: column;
}

.menu-item {
  padding: 10px 12px;
  border: 0;
  border-radius: 9px;
  background: transparent;
  text-align: left;
  font-size: 12px;
  color: var(--ink-2);
  cursor: pointer;
  transition: background 0.16s ease, color 0.16s ease;
}

.menu-item:hover {
  background: rgba(255, 255, 255, 0.06);
  color: var(--ink);
}

.menu-item.danger {
  color: #ffb4b4;
}

.menu-enter-active,
.menu-leave-active {
  transition: opacity 0.16s ease, transform 0.16s ease;
}

.menu-enter-from,
.menu-leave-to {
  opacity: 0;
  transform: translateY(-6px);
}

@media (max-width: 1080px) {
  .nav {
    display: none;
  }
}

@media (max-width: 720px) {
  .topline-inner {
    justify-content: space-between;
  }

  .topline-links {
    display: none;
  }

  .topline-right {
    gap: 0;
  }

  .theme-switch {
    height: 22px;
    padding: 0 7px;
    font-size: 7px;
  }

  .promo {
    max-width: 100%;
    flex: 1;
    min-width: 0;
    font-size: 8px;
  }

  .promo-extra,
  .promo .slash {
    display: none;
  }

  .header-main {
    flex-wrap: wrap;
    height: auto;
    padding: 10px 12px 12px;
    gap: 8px;
    row-gap: 10px;
  }

  .brand {
    order: 1;
    gap: 8px;
  }

  .brand-mark {
    width: 34px;
    height: 34px;
    font-size: 17px;
  }

  .brand-text strong {
    font-size: 14px;
    letter-spacing: 0.04em;
  }

  .brand-text small {
    display: none;
  }

  .actions {
    order: 2;
    margin-left: auto;
    gap: 4px;
  }

  .cart-link {
    width: 36px;
    height: 36px;
  }

  .search {
    order: 3;
    flex: 1 0 100%;
    max-width: none;
    min-width: 0;
    height: 38px;
    margin-left: 0;
  }

  .search-btn {
    padding: 0 14px;
  }

  .username {
    display: none;
  }

  .btn-sm {
    height: 34px;
    padding: 0 9px;
    font-size: 12px;
  }
}
</style>
