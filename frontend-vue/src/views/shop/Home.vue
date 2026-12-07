<template>
  <div class="shop-page">
    <AppHeader />

    <main>
      <!-- ======================= 首屏：分类导航 + 主视觉 ======================= -->
      <section class="hero container">
        <aside class="category-rail">
          <header class="rail-head">
            <span>全部分类</span>
            <small>{{ categories.length }} 个品类</small>
          </header>
          <ul class="rail-list">
            <li v-for="category in categories" :key="category.categoryId">
              <router-link :to="{ path: '/products', query: { categoryId: category.categoryId } }">
                <span class="rail-name">{{ category.categoryName }}</span>
                <span class="rail-children">
                  {{ (category.children || []).map((child) => child.categoryName).join(' / ') }}
                </span>
              </router-link>
            </li>
          </ul>
          <router-link to="/products" class="rail-more">浏览全部商品 →</router-link>
        </aside>

        <div class="banner" @mouseenter="pause" @mouseleave="resume">
          <div
            v-for="(slide, index) in slides"
            :key="slide.title"
            class="slide"
            :class="[{ active: index === current }, slide.tone]"
          >
            <div class="slide-copy">
              <span class="slide-kicker">{{ slide.kicker }}</span>
              <h1>{{ slide.title }}</h1>
              <p>{{ slide.desc }}</p>
              <router-link :to="slide.link" class="btn btn-primary btn-sm slide-cta">{{ slide.cta }}</router-link>
            </div>
            <div class="slide-art" aria-hidden="true">
              <div class="art-ring" />
              <div class="art-card">
                <span class="art-label">{{ slide.badge }}</span>
                <strong>{{ slide.price }}</strong>
              </div>
            </div>
          </div>
          <div class="dots">
            <button
              v-for="(slide, index) in slides"
              :key="slide.title"
              type="button"
              :class="{ active: index === current }"
              :aria-label="`切换到第 ${index + 1} 张`"
              @click="go(index)"
            />
          </div>
        </div>

        <aside class="user-panel card">
          <div class="user-head">
            <span class="avatar-lg">{{ isLoggedIn ? displayName.slice(0, 1) : '鸟' }}</span>
            <div>
              <strong>{{ isLoggedIn ? `你好，${displayName}` : '欢迎来到小鸟购物系统' }}</strong>
              <p>{{ isLoggedIn ? '会员专属好物已为你准备' : '登录后可同步购物车与订单' }}</p>
            </div>
          </div>

          <div v-if="isLoggedIn" class="quick-actions">
            <router-link to="/orders"><span>订单</span><small>查看全部</small></router-link>
            <router-link to="/cart"><span>购物车</span><small>{{ cartCount }} 件</small></router-link>
            <router-link to="/favorites"><span>收藏夹</span><small>我的心头好</small></router-link>
            <router-link to="/profile"><span>个人中心</span><small>地址与安全</small></router-link>
          </div>
          <div v-else class="quick-actions">
            <router-link to="/login"><span>立即登录</span><small>同步订单</small></router-link>
            <router-link to="/register"><span>注册账号</span><small>新人礼遇</small></router-link>
          </div>

          <div class="panel-promo">
            <span class="tag tag-gold">服务承诺</span>
            <p>正品保障 · 48h 发货 · 七天无理由退换</p>
          </div>
        </aside>
      </section>

      <!-- ======================= 快捷分类 ======================= -->
      <section class="container cat-tiles">
        <router-link
          v-for="(tile, index) in categoryTiles"
          :key="tile.categoryId"
          :to="{ path: '/products', query: { categoryId: tile.categoryId } }"
          class="cat-tile"
          :class="`tone-${index % 4}`"
        >
          <span class="tile-icon">{{ tile.icon }}</span>
          <span class="tile-name">{{ tile.categoryName }}</span>
          <span class="tile-desc">{{ tile.desc }}</span>
        </router-link>
      </section>

      <!-- ======================= 今日精选 ======================= -->
      <section class="container section">
        <div class="section-head">
          <div>
            <div class="section-title">今日精选</div>
            <div class="section-sub">Editor's pick · 编辑部本周挑出的三件好物</div>
          </div>
          <router-link to="/products" class="link-more">更多好物 →</router-link>
        </div>

        <div v-if="featured.length" class="feature-grid">
          <router-link
            v-for="(item, index) in featured"
            :key="item.productId"
            :to="`/product/${item.productId}`"
            class="feature-card"
            :class="{ large: index === 0 }"
          >
            <img
              :src="resolveImage(item.imgUrl, item.name, item.productId)"
              :alt="item.name"
              @error="setImageFallback($event, item.name, item.productId)"
            />
            <div class="feature-body">
              <span class="feature-index">0{{ index + 1 }}</span>
              <h3>{{ item.name }}</h3>
              <p>{{ item.description || '来自 ' + (item.merchantName || '小鸟购物系统') + ' 的当季选品。' }}</p>
              <div class="feature-foot">
                <span class="price">
                  <span class="symbol">¥</span>
                  <span class="digits">{{ money(item.price) }}</span>
                </span>
                <span class="feature-link">查看详情 →</span>
              </div>
            </div>
          </router-link>
        </div>
        <div v-else class="feature-skeleton">
          <div v-for="i in 3" :key="i" class="skeleton" />
        </div>
      </section>

      <!-- ======================= 全部商品 ======================= -->
      <section class="container section">
        <div class="section-head">
          <div>
            <div class="section-title">正在上架</div>
            <div class="section-sub">All products · 按上架时间排序</div>
          </div>
          <div class="sort-chips">
            <router-link to="/products" class="chip">全部</router-link>
            <router-link :to="{ path: '/products', query: { sort: 'priceAsc' } }" class="chip">价格从低到高</router-link>
            <router-link :to="{ path: '/products', query: { sort: 'priceDesc' } }" class="chip">价格从高到低</router-link>
          </div>
        </div>

        <div v-if="loading" class="product-grid">
          <div v-for="i in 8" :key="i" class="skeleton card-skeleton" />
        </div>
        <div v-else-if="products.length" class="product-grid">
          <ProductCard v-for="product in products" :key="product.productId" :product="product" />
        </div>
        <EmptyState
          v-else
          title="商品正在补货"
          description="商家正在准备新品，稍后再来看看吧"
          action-text="刷新"
          @action="loadProducts"
        />
      </section>

      <!-- ======================= 品牌声明 ======================= -->
      <section class="container editorial">
        <div class="editorial-copy">
          <span class="kicker">SINCE 2026</span>
          <h2>不追热点，<br />只挑值得久用的东西。</h2>
          <p>小鸟购物系统的选品标准只有三条：材质可靠、工艺扎实、售后可追溯。我们相信好物会陪你很久。</p>
        </div>
        <div class="editorial-grid">
          <div v-for="item in values" :key="item.title" class="value-item">
            <span>{{ item.mark }}</span>
            <strong>{{ item.title }}</strong>
            <p>{{ item.desc }}</p>
          </div>
        </div>
      </section>
    </main>

    <AppFooter />
  </div>
</template>

<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import AppHeader from '../../components/layout/AppHeader.vue'
import AppFooter from '../../components/layout/AppFooter.vue'
import ProductCard from '../../components/product/ProductCard.vue'
import EmptyState from '../../components/common/EmptyState.vue'
import { categoryApi, productApi } from '../../api/shop'
import { cartCount, displayName, isLoggedIn } from '../../store/session'
import { money, resolveImage, setImageFallback } from '../../utils/format'
import type { Category, Product } from '../../types'

/**
 * 商城首页：
 * 分类导航 + 轮播主视觉 + 快捷分类 + 精选 + 商品墙 + 品牌说明。
 * 分类与商品都来自后端真实接口，未登录也可正常浏览。
 */
const categories = ref<Category[]>([])
const products = ref<Product[]>([])
const featured = ref<Product[]>([])
const loading = ref(true)
const current = ref(0)
let timer: number | undefined

const slides = [
  {
    kicker: 'AUTUMN EDIT / 2026',
    title: '把秋天，穿在身上',
    desc: '轻暖材质与低饱和色调，适合通勤也适合周末。',
    cta: '去看本季新品',
    link: '/products',
    badge: '新品上架',
    price: '¥199 起',
    tone: 'tone-ink',
  },
  {
    kicker: 'HOME & LIVING',
    title: '让日常，慢一点',
    desc: '木质、陶土与暖光，为租来的小屋添一点安定感。',
    cta: '逛逛生活好物',
    link: '/products',
    badge: '编辑推荐',
    price: '¥89 起',
    tone: 'tone-warm',
  },
  {
    kicker: 'TECH SELECT',
    title: '顺手的数码，才值得每天用',
    desc: '性能与手感都在线，平台直采、官方质保。',
    cta: '查看数码专区',
    link: '/products',
    badge: '限时直降',
    price: '¥899 起',
    tone: 'tone-cool',
  },
]

const tileMeta: Record<string, { icon: string; desc: string }> = {
  数码: { icon: '⚡', desc: '手机 · 配件 · 音频' },
  衣服: { icon: '🧥', desc: '当季穿搭与基础款' },
  日用品: { icon: '🕯️', desc: '让家更舒服的小物' },
}

const categoryTiles = computed(() =>
  categories.value.slice(0, 4).map((category) => ({
    categoryId: category.categoryId,
    categoryName: category.categoryName,
    icon: tileMeta[category.categoryName]?.icon || '◈',
    desc: tileMeta[category.categoryName]?.desc || (category.children || []).map((c) => c.categoryName).join(' · ') || '精选好物',
  })),
)

const values = [
    { mark: '01', title: '源头直采', desc: '与品牌方/一级代理合作，价格与货源都可追溯' },
    { mark: '02', title: '真实评价', desc: '只展示完成订单后的评价，不做虚假营销' },
    { mark: '03', title: '售后兜底', desc: '商家未及时处理时，平台客服介入并兜底退款' },
]

function go(index: number) {
  current.value = index
}

function pause() {
  if (timer) {
    window.clearInterval(timer)
    timer = undefined
  }
}

function resume() {
  pause()
  timer = window.setInterval(() => {
    current.value = (current.value + 1) % slides.length
  }, 5200)
}

async function loadCategories() {
  try {
    categories.value = await categoryApi.tree()
  } catch {
    categories.value = []
  }
}

async function loadProducts() {
  loading.value = true
  try {
    const [page, picks] = await Promise.all([
      productApi.list({ pageNum: 1, pageSize: 8 }),
      productApi.recommend(3),
    ])
    products.value = page.list
    featured.value = picks
  } catch {
    products.value = []
    featured.value = []
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadCategories()
  loadProducts()
  resume()
})

onBeforeUnmount(pause)
</script>

<style scoped>
.shop-page {
  min-height: 100vh;
}

main {
  padding-top: 28px;
}

/* --------------------------- 首屏布局 --------------------------- */
.hero {
  display: grid;
  grid-template-columns: 230px 1fr 268px;
  gap: 20px;
  align-items: stretch;
}

.category-rail {
  display: flex;
  flex-direction: column;
  padding: 18px 6px 12px;
  border: 1px solid var(--line);
  border-radius: var(--radius);
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.055), rgba(255, 255, 255, 0.02)),
    rgba(8, 12, 20, 0.55);
  box-shadow: var(--shadow-sm);
  backdrop-filter: blur(18px);
}

.rail-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  padding: 0 14px 12px;
  border-bottom: 1px solid var(--line);
}

.rail-head span {
  font-family: var(--font-display);
  font-size: 15px;
  letter-spacing: 0.1em;
}

.rail-head small {
  font-size: 10px;
  color: var(--ink-3);
  letter-spacing: 0.08em;
}

.rail-list {
  display: flex;
  flex-direction: column;
  gap: 2px;
  padding: 10px 0;
}

.rail-list a {
  display: flex;
  flex-direction: column;
  gap: 3px;
  padding: 9px 14px;
  border-radius: 10px;
  transition: background 0.18s ease;
}

.rail-list a:hover {
  background: var(--bg-deep);
}

.rail-name {
  font-size: 14px;
  font-weight: 600;
}

.rail-children {
  font-size: 11px;
  color: var(--ink-3);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.rail-more {
  margin-top: auto;
  padding: 12px 14px 4px;
  font-size: 12px;
  color: var(--brand);
  border-top: 1px dashed var(--line);
}

/* --------------------------- 轮播 --------------------------- */
.banner {
  position: relative;
  min-height: 420px;
  border-radius: var(--radius-lg);
  overflow: hidden;
  border: 1px solid var(--line);
  box-shadow: var(--shadow-md);
}

.slide {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  padding: 44px 48px;
  opacity: 0;
  transform: scale(1.02);
  transition: opacity 0.7s ease, transform 0.9s ease;
  pointer-events: none;
}

.slide.active {
  opacity: 1;
  transform: none;
  pointer-events: auto;
}

.slide.tone-ink {
  background:
    radial-gradient(620px 340px at 76% 24%, rgba(210, 235, 255, 0.3), transparent 64%),
    linear-gradient(128deg, #070b12 0%, #0b1624 55%, #102a46 100%);
  color: #f4f8ff;
}

.slide.tone-warm {
  background:
    radial-gradient(560px 300px at 80% 20%, rgba(227, 199, 154, 0.2), transparent 60%),
    linear-gradient(128deg, #0a0c12 0%, #16131b 58%, #241a22 100%);
  color: #f6efe6;
}

.slide.tone-cool {
  background:
    radial-gradient(560px 300px at 22% 80%, rgba(120, 180, 255, 0.26), transparent 62%),
    linear-gradient(128deg, #060d16 0%, #081826 58%, #0b2436 100%);
  color: #eaf5ff;
}

.slide-copy {
  max-width: 420px;
}

.slide-kicker {
  font-size: 11px;
  letter-spacing: 0.26em;
  opacity: 0.7;
}

.slide-copy h1 {
  margin-top: 16px;
  font-family: var(--font-display);
  font-size: clamp(30px, 3.4vw, 46px);
  font-weight: 600;
  line-height: 1.2;
  letter-spacing: 0.02em;
}

.slide-copy p {
  margin-top: 18px;
  max-width: 360px;
  font-size: 13px;
  line-height: 1.9;
  opacity: 0.82;
}

.slide-cta {
  margin-top: 26px;
}

.slide.tone-ink .slide-cta,
.slide .slide-cta {
  background: #ffffff;
  color: #05070b;
  box-shadow: 0 0 32px rgba(160, 210, 255, 0.25);
}

.slide-art {
  position: relative;
  width: 260px;
  height: 300px;
  flex-shrink: 0;
  display: grid;
  place-items: center;
}

.art-ring {
  position: absolute;
  width: 260px;
  height: 260px;
  border-radius: 50%;
  border: 1px solid currentColor;
  opacity: 0.28;
}

.art-ring::after {
  content: '';
  position: absolute;
  inset: 28px;
  border-radius: 50%;
  border: 1px dashed currentColor;
  opacity: 0.5;
}

.art-card {
  position: relative;
  width: 190px;
  padding: 22px;
  border-radius: 18px;
  background: rgba(8, 14, 24, 0.55);
  border: 1px solid rgba(255, 255, 255, 0.16);
  box-shadow: 0 22px 44px rgba(0, 0, 0, 0.35);
  color: #f4f8ff;
  text-align: center;
  transform: rotate(-4deg);
  backdrop-filter: blur(14px);
}

.art-card .art-label {
  display: block;
  font-size: 11px;
  letter-spacing: 0.18em;
  color: var(--ink-3);
}

.art-card strong {
  display: block;
  margin-top: 12px;
  font-family: var(--font-display);
  font-size: 30px;
  color: var(--brand);
}

.dots {
  position: absolute;
  left: 48px;
  bottom: 26px;
  display: flex;
  gap: 8px;
  z-index: 2;
}

.dots button {
  width: 22px;
  height: 3px;
  border: 0;
  border-radius: 99px;
  background: rgba(255, 255, 255, 0.28);
  cursor: pointer;
  transition: width 0.25s ease, background 0.25s ease;
}

.dots button.active {
  width: 38px;
  background: #ffffff;
  box-shadow: 0 0 14px rgba(180, 220, 255, 0.7);
}

.slide.tone-warm .dots button {
  background: rgba(255, 255, 255, 0.28);
}

.slide.tone-warm .dots button.active,
.slide.tone-cool .dots button.active {
  background: #ffffff;
}

/* --------------------------- 用户面板 --------------------------- */
.user-panel {
  padding: 18px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.user-head {
  display: flex;
  align-items: center;
  gap: 12px;
}

.avatar-lg {
  width: 46px;
  height: 46px;
  display: grid;
  place-items: center;
  border-radius: 50%;
  background: linear-gradient(135deg, rgba(169, 210, 255, 0.35), rgba(74, 136, 255, 0.18));
  border: 1px solid var(--line);
  color: #eaf5ff;
  font-family: var(--font-display);
  font-size: 17px;
}

.user-head strong {
  font-size: 14px;
}

.user-head p {
  margin-top: 4px;
  font-size: 11px;
  color: var(--ink-3);
}

.quick-actions {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
}

.quick-actions a {
  display: flex;
  flex-direction: column;
  gap: 3px;
  padding: 12px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.035);
  border: 1px solid var(--line);
  transition: border-color 0.2s ease, transform 0.2s ease, background 0.2s ease;
}

.quick-actions a:hover {
  border-color: rgba(169, 210, 255, 0.45);
  background: rgba(169, 210, 255, 0.07);
  transform: translateY(-2px);
}

.quick-actions span {
  font-size: 13px;
  font-weight: 600;
}

.quick-actions small {
  font-size: 10px;
  color: var(--ink-3);
}

.panel-promo {
  margin-top: auto;
  padding-top: 16px;
  border-top: 1px dashed var(--line);
}

.panel-promo p {
  margin-top: 10px;
  font-size: 11px;
  color: var(--ink-3);
  line-height: 1.7;
}

/* --------------------------- 快捷分类 --------------------------- */
.cat-tiles {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-top: 24px;
}

.cat-tile {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 18px;
  border-radius: var(--radius);
  border: 1px solid var(--line);
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.055), rgba(255, 255, 255, 0.02)),
    rgba(8, 12, 20, 0.5);
  backdrop-filter: blur(16px);
  transition: transform 0.22s ease, box-shadow 0.22s ease, border-color 0.22s ease;
}

.cat-tile:hover {
  transform: translateY(-3px);
  border-color: rgba(169, 210, 255, 0.4);
  box-shadow: var(--shadow-md);
}

.tile-icon {
  width: 42px;
  height: 42px;
  display: grid;
  place-items: center;
  border-radius: 12px;
  font-size: 18px;
  background: var(--bg-deep);
}

.tone-0 .tile-icon {
  background: rgba(169, 210, 255, 0.12);
}

.tone-1 .tile-icon {
  background: rgba(127, 224, 176, 0.1);
}

.tone-2 .tile-icon {
  background: rgba(227, 199, 154, 0.1);
}

.tone-3 .tile-icon {
  background: rgba(155, 183, 212, 0.12);
}

.tile-name {
  font-size: 14px;
  font-weight: 600;
}

.tile-desc {
  margin-left: auto;
  font-size: 11px;
  color: var(--ink-3);
}

/* --------------------------- 精选 --------------------------- */
.feature-grid {
  display: grid;
  grid-template-columns: 1.4fr 1fr 1fr;
  gap: 18px;
}

.feature-card {
  position: relative;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border-radius: var(--radius-lg);
  border: 1px solid var(--line);
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.05), rgba(255, 255, 255, 0.015)),
    rgba(8, 12, 20, 0.5);
  backdrop-filter: blur(16px);
  transition: transform 0.25s ease, box-shadow 0.25s ease, border-color 0.25s ease;
}

.feature-card:hover {
  transform: translateY(-4px);
  border-color: rgba(169, 210, 255, 0.42);
  box-shadow: var(--shadow-lg);
}

.feature-card img {
  width: 100%;
  height: 260px;
  object-fit: cover;
}

.feature-card.large img {
  height: 320px;
}

.feature-body {
  padding: 20px 22px 24px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.feature-index {
  font-family: var(--font-display);
  font-size: 12px;
  color: var(--brand);
  letter-spacing: 0.2em;
}

.feature-body h3 {
  font-size: 18px;
}

.feature-body p {
  font-size: 12px;
  line-height: 1.8;
  color: var(--ink-3);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.feature-foot {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-top: auto;
  padding-top: 8px;
}

.feature-link {
  font-size: 12px;
  color: var(--ink-3);
}

.feature-card:hover .feature-link {
  color: var(--brand);
}

.feature-skeleton {
  display: grid;
  grid-template-columns: 1.4fr 1fr 1fr;
  gap: 18px;
}

.feature-skeleton div {
  height: 360px;
  border-radius: var(--radius-lg);
}

/* --------------------------- 商品墙 --------------------------- */
.sort-chips {
  display: flex;
  gap: 8px;
}

.chip {
  padding: 7px 14px;
  border-radius: 999px;
  border: 1px solid var(--line);
  background: var(--surface);
  font-size: 12px;
  color: var(--ink-2);
  transition: all 0.18s ease;
}

.chip:hover {
  border-color: var(--ink);
  color: var(--ink);
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 18px;
}

.card-skeleton {
  height: 340px;
  border-radius: var(--radius);
}

/* --------------------------- 品牌说明 --------------------------- */
.editorial {
  display: grid;
  grid-template-columns: 1fr 1.1fr;
  gap: 40px;
  margin-top: 72px;
  padding: 48px;
  border-radius: 28px;
  border: 1px solid var(--line);
  background:
    radial-gradient(520px 320px at 90% 10%, rgba(120, 180, 255, 0.18) 0%, rgba(120, 180, 255, 0) 70%),
    rgba(8, 12, 20, 0.6);
  color: #f3f7ff;
  backdrop-filter: blur(18px);
}

.kicker {
  font-size: 11px;
  letter-spacing: 0.28em;
  opacity: 0.6;
}

.editorial-copy h2 {
  margin-top: 18px;
  font-family: var(--font-display);
  font-size: clamp(26px, 2.8vw, 38px);
  font-weight: 600;
  line-height: 1.35;
}

.editorial-copy p {
  margin-top: 20px;
  max-width: 380px;
  font-size: 13px;
  line-height: 2;
  opacity: 0.75;
}

.editorial-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 18px;
  padding-left: 40px;
  border-left: 1px solid rgba(255, 255, 255, 0.14);
}

.value-item {
  display: grid;
  grid-template-columns: 44px 110px 1fr;
  gap: 16px;
  align-items: baseline;
}

.value-item span {
  font-family: var(--font-mono);
  font-size: 11px;
  color: #a9d2ff;
  letter-spacing: 0.14em;
}

.value-item strong {
  font-size: 14px;
}

.value-item p {
  font-size: 12px;
  line-height: 1.8;
  color: rgba(243, 247, 255, 0.62);
}

@media (max-width: 1180px) {
  .hero {
    grid-template-columns: 210px 1fr;
  }

  .user-panel {
    display: none;
  }

  .product-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 900px) {
  .hero {
    grid-template-columns: 1fr;
  }

  .category-rail {
    order: 2;
    flex-direction: row;
    flex-wrap: wrap;
    padding: 12px;
    gap: 6px;
  }

  .rail-head,
  .rail-more {
    width: 100%;
  }

  .rail-list {
    flex-direction: row;
    flex-wrap: wrap;
    padding: 0;
  }

  .rail-children {
    display: none;
  }

  .banner {
    min-height: 380px;
  }

  .slide {
    padding: 32px 26px;
  }

  .slide-art {
    display: none;
  }

  .cat-tiles {
    grid-template-columns: repeat(2, 1fr);
  }

  .feature-grid,
  .feature-skeleton {
    grid-template-columns: 1fr;
  }

  .product-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .editorial {
    grid-template-columns: 1fr;
    padding: 32px;
  }

  .editorial-grid {
    padding-left: 0;
    border-left: 0;
  }
}

@media (max-width: 560px) {
  .cat-tiles {
    grid-template-columns: 1fr;
  }

  .product-grid {
    grid-template-columns: 1fr 1fr;
    gap: 12px;
  }

  .value-item {
    grid-template-columns: 1fr;
    gap: 6px;
  }
}
</style>
