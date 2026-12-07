<template>
  <div class="shop-page">
    <AppHeader />

    <main class="container">
      <header class="fav-head">
        <div>
          <nav class="crumb">
            <router-link to="/">首页</router-link><span>/</span><span>我的收藏</span>
          </nav>
          <h1>收藏夹 <small>{{ total }} 件心头好</small></h1>
        </div>
        <router-link to="/products" class="link-more">发现更多 →</router-link>
      </header>

      <div v-if="loading" class="grid">
        <div v-for="i in 4" :key="i" class="skeleton fav-skeleton" />
      </div>

      <div v-else-if="items.length" class="grid">
        <article v-for="item in items" :key="item.productId" class="fav-card card">
          <router-link :to="`/product/${item.productId}`" class="media">
            <img
              :src="resolveImage(item.imgUrl, item.name, item.productId)"
              :alt="item.name"
              @error="setImageFallback($event, item.name, item.productId)"
            />
          </router-link>
          <div class="body">
            <span class="store">{{ item.merchantName }}</span>
            <router-link :to="`/product/${item.productId}`" class="name">{{ item.name }}</router-link>
            <div class="row">
              <span class="price"><span class="symbol">¥</span><span class="digits">{{ money(item.price) }}</span></span>
              <span class="stock">库存 {{ item.stock }}</span>
            </div>
            <div class="actions">
              <button class="btn btn-sm btn-primary" type="button" @click="addToCart(item)">加入购物车</button>
              <button class="btn btn-sm btn-ghost" type="button" @click="remove(item)">取消收藏</button>
            </div>
          </div>
        </article>
      </div>

      <EmptyState
        v-else
        title="收藏夹还是空的"
        description="看到喜欢的商品，点一下商品卡片右上角的心形就能收藏"
        action-text="去逛逛"
        mark="♡"
        @action="router.push('/products')"
      />

      <PagerBar v-if="items.length" :page-num="pageNum" :page-size="pageSize" :total="total" @change="changePage" />
    </main>

    <AppFooter />
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AppHeader from '../../components/layout/AppHeader.vue'
import AppFooter from '../../components/layout/AppFooter.vue'
import EmptyState from '../../components/common/EmptyState.vue'
import PagerBar from '../../components/common/PagerBar.vue'
import { cartApi, favoriteApi } from '../../api/shop'
import type { Product } from '../../types'
import { money, resolveImage, setImageFallback } from '../../utils/format'

/** 收藏夹：展示在售的收藏商品，支持取消收藏与一键加购 */
const router = useRouter()
const items = ref<Product[]>([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = 8
const loading = ref(true)

async function load() {
  loading.value = true
  try {
    const page = await favoriteApi.list(pageNum.value, pageSize)
    items.value = page.list
    total.value = page.total
  } catch {
    items.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function changePage(page: number) {
  pageNum.value = page
  load()
}

async function addToCart(item: Product) {
  try {
    await cartApi.add(item.productId, 1)
    ElMessage.success('已加入购物车')
    window.dispatchEvent(new CustomEvent('cart-updated'))
  } catch {
    /* ignore */
  }
}

async function remove(item: Product) {
  try {
    await favoriteApi.remove(item.productId)
    items.value = items.value.filter((row) => row.productId !== item.productId)
    total.value = Math.max(0, total.value - 1)
    ElMessage.success('已取消收藏')
  } catch {
    /* ignore */
  }
}

onMounted(load)
</script>

<style scoped>
.shop-page {
  min-height: 100vh;
}

.fav-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  padding: 8px 0 24px;
  margin-bottom: 26px;
  border-bottom: 1px solid var(--line);
}

.crumb {
  display: flex;
  gap: 8px;
  font-size: 12px;
  color: var(--ink-3);
}

.crumb a:hover {
  color: var(--brand);
}

.fav-head h1 {
  margin-top: 10px;
  font-family: var(--font-display);
  font-size: 32px;
  letter-spacing: 0.04em;
}

.fav-head h1 small {
  margin-left: 10px;
  font-family: var(--font-sans);
  font-size: 12px;
  font-weight: 400;
  color: var(--ink-3);
}

.grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 18px;
}

.fav-card {
  overflow: hidden;
  display: flex;
  flex-direction: column;
  transition: transform 0.24s ease, box-shadow 0.24s ease;
}

.fav-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-md);
}

.media {
  aspect-ratio: 1 / 1;
  display: block;
  background: var(--bg-deep);
  overflow: hidden;
}

.media img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.4s ease;
}

.fav-card:hover .media img {
  transform: scale(1.04);
}

.body {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 14px 16px 18px;
}

.store {
  font-size: 11px;
  letter-spacing: 0.06em;
  color: var(--ink-3);
}

.name {
  font-size: 14px;
  font-weight: 600;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  min-height: 38px;
}

.row {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
}

.stock {
  font-size: 11px;
  color: var(--ink-3);
}

.actions {
  display: flex;
  gap: 8px;
  margin-top: 6px;
}

.actions .btn {
  flex: 1;
}

.fav-skeleton {
  height: 300px;
  border-radius: var(--radius);
}

@media (max-width: 1080px) {
  .grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 760px) {
  .grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
