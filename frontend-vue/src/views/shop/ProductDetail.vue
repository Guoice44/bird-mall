<template>
  <div class="shop-page">
    <AppHeader />

    <main class="container">
      <nav class="crumb">
        <router-link to="/">首页</router-link>
        <span>/</span>
        <router-link :to="{ path: '/products', query: { categoryId: product?.categoryId } }">
          {{ product?.categoryName || '全部商品' }}
        </router-link>
        <span>/</span>
        <span>{{ product?.name || '商品详情' }}</span>
      </nav>

      <section v-if="product" class="detail-layout">
        <div class="gallery">
          <div class="main-image">
            <img
              :src="activeImage"
              :alt="product.name"
              @error="setImageFallback($event, product.name, product.productId)"
            />
            <span v-if="product.status !== 2" class="offline">该商品已下架</span>
          </div>
          <div class="thumbs">
            <button
              v-for="(image, index) in gallery"
              :key="index"
              type="button"
              class="thumb"
              :class="{ active: index === activeIndex }"
              @click="activeIndex = index"
            >
              <img
                :src="image"
                :alt="`预览图 ${index + 1}`"
                @error="setImageFallback($event, product.name, product.productId + index)"
              />
            </button>
          </div>
        </div>

        <div class="info">
          <div class="store-line">
            <span class="store-badge">{{ product.merchantName || '小鸟购物系统自营' }}</span>
            <span class="tag tag-gold">平台审核通过</span>
          </div>

          <h1>{{ product.name }}</h1>
          <p class="subtitle">{{ product.description || '官方正品，支持七天无理由退换' }}</p>

          <div class="price-panel">
            <div class="price-main">
              <span class="label">到手价</span>
              <span class="price price-lg">
                <span class="symbol">¥</span>
                <span class="digits">{{ money(product.price) }}</span>
              </span>
            </div>
            <div class="price-meta">
              <span>库存 {{ product.stock }} 件</span>
              <span>·</span>
              <span>48 小时内发货</span>
              <span>·</span>
              <span>七天无理由</span>
            </div>
          </div>

          <div class="purchase">
            <div class="qty">
              <span>数量</span>
              <div class="stepper">
                <button type="button" :disabled="quantity <= 1" @click="quantity = Math.max(1, quantity - 1)">−</button>
                <input v-model.number="quantity" type="number" min="1" :max="product.stock" />
                <button type="button" :disabled="quantity >= product.stock" @click="quantity = Math.min(product.stock, quantity + 1)">+</button>
              </div>
              <span class="stock-tip">最多可购 {{ product.stock }} 件</span>
            </div>

            <div class="actions">
              <button class="btn btn-outline" type="button" @click="addToCart">
                <svg viewBox="0 0 24 24" class="icon" aria-hidden="true">
                  <path d="M4 5h2l2.2 10.2a2 2 0 0 0 2 1.6h6.9a2 2 0 0 0 2-1.6L21 8H7" fill="none" stroke="currentColor" stroke-width="1.7" />
                </svg>
                加入购物车
              </button>
              <button class="btn btn-brand" type="button" @click="buyNow">立即购买</button>
              <button class="btn btn-ghost fav-btn" :class="{ active: favorited }" type="button" @click="toggleFavorite">
                {{ favorited ? '♥ 已收藏' : '♡ 收藏' }}
              </button>
            </div>
          </div>

          <div class="services">
            <span v-for="item in services" :key="item" class="service-item">
              <i>✓</i>{{ item }}
            </span>
          </div>
        </div>
      </section>

      <div v-else-if="loading" class="detail-skeleton">
        <div class="skeleton skeleton-media" />
        <div class="skeleton skeleton-info" />
      </div>

      <EmptyState
        v-else
        title="商品走丢了"
        description="可能已下架或链接有误，去首页看看其他好物吧"
        action-text="回到首页"
        @action="router.push('/')"
      />

      <section v-if="product" class="detail-tabs card">
        <div class="tab-head">
          <button
            v-for="tab in tabs"
            :key="tab.value"
            type="button"
            :class="{ active: activeTab === tab.value }"
            @click="activeTab = tab.value"
          >
            {{ tab.label }}
          </button>
        </div>

        <div v-if="activeTab === 'desc'" class="tab-body">
          <h3>商品详情</h3>
          <p class="desc-text">{{ product.description || '商家暂未填写详细描述，可咨询客服了解商品细节。' }}</p>
          <div class="spec-grid">
            <div v-for="spec in specs" :key="spec.label" class="spec-row">
              <span>{{ spec.label }}</span>
              <strong>{{ spec.value }}</strong>
            </div>
          </div>
        </div>

        <div v-else-if="activeTab === 'service'" class="tab-body">
          <h3>售后与配送</h3>
          <ul class="service-list">
            <li v-for="item in serviceDetails" :key="item.title">
              <strong>{{ item.title }}</strong>
              <p>{{ item.desc }}</p>
            </li>
          </ul>
        </div>

        <div v-else class="tab-body">
          <h3>买家评价</h3>
          <p class="desc-text">
            评价功能将在后续版本开放。当前版本可在「我的订单」中查看已完成订单，并对商品发起售后申请。
          </p>
        </div>
      </section>

      <section v-if="related.length" class="section">
        <div class="section-head">
          <div>
            <div class="section-title">你可能还会喜欢</div>
            <div class="section-sub">More from bird mall</div>
          </div>
        </div>
        <div class="related-grid">
          <ProductCard v-for="item in related" :key="item.productId" :product="item" />
        </div>
      </section>
    </main>

    <AppFooter />
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AppHeader from '../../components/layout/AppHeader.vue'
import AppFooter from '../../components/layout/AppFooter.vue'
import ProductCard from '../../components/product/ProductCard.vue'
import EmptyState from '../../components/common/EmptyState.vue'
import { cartApi, favoriteApi, productApi } from '../../api/shop'
import { isConsumer, isLoggedIn } from '../../store/session'
import type { Product } from '../../types'
import { money, resolveImage, setImageFallback } from '../../utils/format'

/**
 * 商品详情页：画廊 + 价格区 + 购买操作 + 图文详情 + 猜你喜欢。
 */
const route = useRoute()
const router = useRouter()
const product = ref<Product | null>(null)
const loading = ref(true)
const quantity = ref(1)
const activeIndex = ref(0)
const activeTab = ref('desc')
const favorited = ref(false)
const related = ref<Product[]>([])

const tabs = [
  { value: 'desc', label: '商品详情' },
  { value: 'service', label: '售后与配送' },
  { value: 'reviews', label: '买家评价' },
]

const services = ['正品保障', '48h 发货', '七天无理由', '平台客服介入']

const specs = computed(() => [
  { label: '商品编号', value: product.value ? `SG-${String(product.value.productId).padStart(6, '0')}` : '—' },
  { label: '所属分类', value: product.value?.categoryName || '未分类' },
  { label: '供货店铺', value: product.value?.merchantName || '小鸟购物系统自营' },
  { label: '上架时间', value: product.value?.createTime ? String(product.value.createTime).slice(0, 10) : '—' },
  { label: '当前库存', value: `${product.value?.stock ?? 0} 件` },
])

const serviceDetails = [
  { title: '发货时效', desc: '商家承诺付款后 48 小时内发货，节假日顺延；预售商品以详情页说明为准。' },
  { title: '退换政策', desc: '签收后 7 天内，商品不影响二次销售可申请无理由退换，运费按平台规则承担。' },
  { title: '售后流程', desc: '订单详情页提交退款申请 → 商家审核 → 平台终审 → 原路退回（教学环境为模拟退款）。' },
]

const gallery = computed(() => {
  if (!product.value) {
    return []
  }
  const images = product.value.images && product.value.images.length > 0
    ? product.value.images
    : [product.value.imgUrl]
  return images.map((image) => resolveImage(image, product.value?.name || '', product.value?.productId || 0))
})

const activeImage = computed(() => gallery.value[activeIndex.value] || gallery.value[0] || '')

function needLogin(): boolean {
  if (!isLoggedIn.value) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return true
  }
  if (!isConsumer.value) {
    ElMessage.warning('请使用消费者账号购买商品')
    return true
  }
  return false
}

async function loadDetail() {
  const id = Number(route.params.id)
  if (!id) {
    loading.value = false
    return
  }
  loading.value = true
  try {
    product.value = await productApi.detail(id)
    activeIndex.value = 0
    quantity.value = 1
    if (isLoggedIn.value && isConsumer.value) {
      const check = await favoriteApi.check(id).catch(() => ({ isFavorited: false }))
      favorited.value = check.isFavorited
    }
    const picks = await productApi.recommend(4)
    related.value = picks.filter((item) => item.productId !== id).slice(0, 4)
  } catch {
    product.value = null
  } finally {
    loading.value = false
  }
}

async function addToCart() {
  if (needLogin() || !product.value) {
    return
  }
  try {
    await cartApi.add(product.value.productId, quantity.value)
    ElMessage.success('已加入购物车')
    window.dispatchEvent(new CustomEvent('cart-updated'))
  } catch {
    /* 错误提示由 http 层处理 */
  }
}

function buyNow() {
  if (needLogin() || !product.value) {
    return
  }
  router.push({
    path: '/checkout',
    query: { source: 'buy', productId: product.value.productId, quantity: quantity.value },
  })
}

async function toggleFavorite() {
  if (needLogin() || !product.value) {
    return
  }
  try {
    if (favorited.value) {
      await favoriteApi.remove(product.value.productId)
      favorited.value = false
      ElMessage.success('已取消收藏')
    } else {
      await favoriteApi.add(product.value.productId)
      favorited.value = true
      ElMessage.success('已加入收藏夹')
    }
  } catch {
    /* ignore */
  }
}

watch(() => route.params.id, loadDetail)
onMounted(loadDetail)
</script>

<style scoped>
.shop-page {
  min-height: 100vh;
}

.crumb {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 24px 0 18px;
  font-size: 12px;
  color: var(--ink-3);
}

.crumb a:hover {
  color: var(--brand);
}

.detail-layout {
  display: grid;
  grid-template-columns: 1.05fr 1fr;
  gap: 40px;
  align-items: start;
}

/* 画廊 */
.gallery {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.main-image {
  position: relative;
  border-radius: var(--radius-lg);
  overflow: hidden;
  border: 1px solid var(--line);
  background: var(--bg-deep);
  aspect-ratio: 1 / 1;
}

.main-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.offline {
  position: absolute;
  inset: 0;
  display: grid;
  place-items: center;
  background: rgba(28, 24, 21, 0.55);
  color: #fff;
  font-size: 16px;
  letter-spacing: 0.1em;
}

.thumbs {
  display: flex;
  gap: 10px;
}

.thumb {
  width: 74px;
  height: 74px;
  padding: 0;
  border: 1px solid var(--line);
  border-radius: 12px;
  overflow: hidden;
  background: rgba(255, 255, 255, 0.04);
  cursor: pointer;
  transition: border-color 0.18s ease;
}

.thumb.active {
  border-color: var(--brand);
}

.thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* 信息区 */
.info {
  display: flex;
  flex-direction: column;
  gap: 14px;
  padding-top: 4px;
}

.store-line {
  display: flex;
  align-items: center;
  gap: 8px;
}

.store-badge {
  padding: 5px 12px;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid var(--line);
  font-size: 12px;
  color: var(--ink-2);
}

.info h1 {
  font-family: var(--font-display);
  font-size: clamp(26px, 2.6vw, 36px);
  line-height: 1.3;
  letter-spacing: 0.01em;
}

.subtitle {
  font-size: 13px;
  line-height: 1.8;
  color: var(--ink-3);
}

.price-panel {
  margin-top: 8px;
  padding: 20px 22px;
  border-radius: var(--radius);
  background:
    radial-gradient(420px 200px at 90% 0%, rgba(120, 180, 255, 0.18), transparent 65%),
    rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(169, 210, 255, 0.22);
  backdrop-filter: blur(16px);
}

.price-main {
  display: flex;
  align-items: baseline;
  gap: 14px;
}

.price-main .label {
  font-size: 12px;
  letter-spacing: 0.1em;
  color: var(--ink-3);
}

.price-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 12px;
  font-size: 12px;
  color: var(--ink-3);
}

.purchase {
  display: flex;
  flex-direction: column;
  gap: 18px;
  margin-top: 6px;
}

.qty {
  display: flex;
  align-items: center;
  gap: 14px;
}

.qty > span {
  font-size: 12px;
  color: var(--ink-3);
}

.stepper {
  display: inline-flex;
  align-items: center;
  border: 1px solid var(--line-strong);
  border-radius: 999px;
  overflow: hidden;
  background: rgba(255, 255, 255, 0.04);
}

.stepper button {
  width: 38px;
  height: 38px;
  border: 0;
  background: transparent;
  font-size: 16px;
  cursor: pointer;
  color: var(--ink-2);
}

.stepper button:disabled {
  color: var(--ink-4);
  cursor: not-allowed;
}

.stepper input {
  width: 54px;
  height: 38px;
  border: 0;
  border-left: 1px solid var(--line);
  border-right: 1px solid var(--line);
  background: transparent;
  color: var(--ink);
  text-align: center;
  outline: none;
  font-variant-numeric: tabular-nums;
}

.stock-tip {
  font-size: 11px;
  color: var(--ink-3);
}

.actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.actions .btn {
  height: 48px;
  padding: 0 26px;
}

.fav-btn.active {
  color: var(--brand);
}

.icon {
  width: 18px;
  height: 18px;
}

.services {
  display: flex;
  flex-wrap: wrap;
  gap: 18px;
  margin-top: 10px;
  padding-top: 18px;
  border-top: 1px dashed var(--line);
  font-size: 12px;
  color: var(--ink-2);
}

.service-item i {
  margin-right: 5px;
  color: var(--success);
  font-style: normal;
}

/* 详情 Tab */
.detail-tabs {
  margin-top: 56px;
  overflow: hidden;
}

.tab-head {
  display: flex;
  border-bottom: 1px solid var(--line);
}

.tab-head button {
  position: relative;
  padding: 18px 28px;
  border: 0;
  background: transparent;
  font-size: 14px;
  color: var(--ink-2);
  cursor: pointer;
}

.tab-head button.active {
  color: var(--ink);
  font-weight: 600;
}

.tab-head button.active::after {
  content: '';
  position: absolute;
  left: 24px;
  right: 24px;
  bottom: -1px;
  height: 2px;
  background: var(--brand);
  border-radius: 99px;
}

.tab-body {
  padding: 28px 32px 36px;
}

.tab-body h3 {
  font-size: 16px;
  margin-bottom: 14px;
}

.desc-text {
  font-size: 13px;
  line-height: 2;
  color: var(--ink-2);
  max-width: 760px;
}

.spec-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 2px;
  margin-top: 28px;
  border: 1px solid var(--line);
  border-radius: 14px;
  overflow: hidden;
  background: var(--line);
}

.spec-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 14px 18px;
  background: rgba(255, 255, 255, 0.035);
  font-size: 12px;
}

.spec-row span {
  color: var(--ink-3);
}

.spec-row strong {
  font-weight: 500;
  color: var(--ink);
}

.service-list {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.service-list li {
  padding-left: 16px;
  border-left: 2px solid var(--brand);
}

.service-list strong {
  font-size: 13px;
}

.service-list p {
  margin-top: 6px;
  font-size: 12px;
  line-height: 1.9;
  color: var(--ink-3);
}

/* 推荐 */
.related-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 18px;
}

/* 骨架 */
.detail-skeleton {
  display: grid;
  grid-template-columns: 1.05fr 1fr;
  gap: 40px;
}

.skeleton-media {
  aspect-ratio: 1 / 1;
  border-radius: var(--radius-lg);
}

.skeleton-info {
  height: 420px;
  border-radius: var(--radius);
}

@media (max-width: 980px) {
  .detail-layout {
    grid-template-columns: 1fr;
    gap: 24px;
  }

  .related-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .detail-skeleton {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 560px) {
  .actions .btn {
    flex: 1;
    padding: 0 16px;
  }

  .tab-head button {
    padding: 14px 16px;
  }

  .tab-body {
    padding: 22px 18px;
  }
}
</style>
