<template>
  <article class="product-card" @click="goDetail">
    <div class="media">
      <img
        :src="resolveImage(product.imgUrl, product.name, product.productId)"
        :alt="product.name"
        loading="lazy"
        @error="setImageFallback($event, product.name, product.productId)"
      />
      <span v-if="product.stock <= 5 && product.stock > 0" class="low-stock">仅剩 {{ product.stock }} 件</span>
      <span v-else-if="product.stock === 0" class="low-stock sold">已售罄</span>
      <button class="fav" :class="{ active: favorited }" type="button" aria-label="收藏" @click.stop="toggleFavorite">
        <svg viewBox="0 0 24 24" aria-hidden="true">
          <path
            d="M12 20s-7-4.6-7-9.4A4.1 4.1 0 0 1 12 7a4.1 4.1 0 0 1 7 3.6C19 15.4 12 20 12 20Z"
            :fill="favorited ? 'currentColor' : 'none'"
            stroke="currentColor"
            stroke-width="1.6"
          />
        </svg>
      </button>
      <button class="quick-add" type="button" @click.stop="addToCart">
        <svg viewBox="0 0 24 24" aria-hidden="true">
          <path d="M4 5h2l2.2 10.2a2 2 0 0 0 2 1.6h6.9a2 2 0 0 0 2-1.6L21 8H7" fill="none" stroke="currentColor" stroke-width="1.7" />
          <path d="M12 8v6M9 11h6" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" />
        </svg>
        加入购物车
      </button>
    </div>
    <div class="body">
      <span class="store">{{ product.merchantName || '小鸟购物系统自营' }}</span>
      <h3 class="name">{{ product.name }}</h3>
      <div class="row">
        <span class="price">
          <span class="symbol">¥</span>
          <span class="digits">{{ money(product.price) }}</span>
        </span>
        <span class="category">{{ product.categoryName || '精选' }}</span>
      </div>
    </div>
  </article>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { cartApi, favoriteApi } from '../../api/shop'
import { isConsumer, isLoggedIn } from '../../store/session'
import type { Product } from '../../types'
import { money, resolveImage, setImageFallback } from '../../utils/format'

const props = defineProps<{ product: Product; favorited?: boolean }>()
const router = useRouter()
const favorited = ref(Boolean(props.favorited))

function goDetail() {
  router.push(`/product/${props.product.productId}`)
}

function needLogin(): boolean {
  if (!isLoggedIn.value) {
    ElMessage.warning('登录后才能操作，正在跳转…')
    router.push('/login')
    return true
  }
  if (!isConsumer.value) {
    ElMessage.warning('请使用消费者账号购买商品')
    return true
  }
  return false
}

async function addToCart() {
  if (needLogin()) {
    return
  }
  if (props.product.stock <= 0) {
    ElMessage.warning('商品暂时售罄')
    return
  }
  try {
    await cartApi.add(props.product.productId, 1)
    ElMessage.success('已加入购物车')
    window.dispatchEvent(new CustomEvent('cart-updated'))
  } catch {
    /* 错误提示由 http 层统一处理 */
  }
}

async function toggleFavorite() {
  if (needLogin()) {
    return
  }
  try {
    if (favorited.value) {
      await favoriteApi.remove(props.product.productId)
      favorited.value = false
      ElMessage.success('已取消收藏')
    } else {
      await favoriteApi.add(props.product.productId)
      favorited.value = true
      ElMessage.success('已收藏')
    }
  } catch {
    /* ignore */
  }
}
</script>

<style scoped>
.product-card {
  display: flex;
  flex-direction: column;
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.055), rgba(255, 255, 255, 0.02)),
    rgba(8, 12, 20, 0.55);
  border: 1px solid var(--line);
  border-radius: var(--radius);
  overflow: hidden;
  cursor: pointer;
  backdrop-filter: blur(16px);
  transition: transform 0.28s cubic-bezier(0.22, 0.61, 0.36, 1), box-shadow 0.28s ease, border-color 0.28s ease;
}

.product-card:hover {
  transform: translateY(-6px);
  border-color: rgba(169, 210, 255, 0.45);
  box-shadow: var(--shadow-lg);
}

.media {
  position: relative;
  aspect-ratio: 1 / 1;
  overflow: hidden;
  background: var(--bg-deep);
}

.media img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.product-card:hover .media img {
  transform: scale(1.05);
}

.low-stock {
  position: absolute;
  top: 12px;
  left: 12px;
  padding: 4px 10px;
  border-radius: 999px;
  background: rgba(5, 7, 11, 0.78);
  border: 1px solid var(--line);
  color: #eaf5ff;
  font-family: var(--font-mono);
  font-size: 9px;
  letter-spacing: 0.08em;
  backdrop-filter: blur(8px);
}

.low-stock.sold {
  background: rgba(255, 255, 255, 0.1);
  color: var(--ink-3);
}

.fav {
  position: absolute;
  top: 10px;
  right: 10px;
  width: 34px;
  height: 34px;
  display: grid;
  place-items: center;
  border: 1px solid var(--line);
  border-radius: 50%;
  background: rgba(5, 7, 11, 0.55);
  color: var(--ink-2);
  cursor: pointer;
  backdrop-filter: blur(8px);
  transition: color 0.2s ease, transform 0.2s ease, background 0.2s ease;
}

.fav:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
  transform: scale(1.06);
}

.fav.active {
  color: var(--brand);
}

.fav svg {
  width: 18px;
  height: 18px;
}

.quick-add {
  position: absolute;
  left: 12px;
  right: 12px;
  bottom: 12px;
  height: 38px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  border: 0;
  border-radius: 999px;
  background: #ffffff;
  color: #05070b;
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
  opacity: 0;
  transform: translateY(8px);
  transition: opacity 0.25s ease, transform 0.25s ease, background 0.2s ease;
}

.product-card:hover .quick-add {
  opacity: 1;
  transform: none;
}

.quick-add:hover {
  background: #cfe6ff;
}

.quick-add svg {
  width: 16px;
  height: 16px;
}

.body {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding: 16px 16px 18px;
}

.store {
  font-family: var(--font-mono);
  font-size: 9px;
  letter-spacing: 0.12em;
  color: var(--ink-3);
  text-transform: uppercase;
}

.name {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  min-height: 40px;
  font-size: 15px;
  font-weight: 600;
  line-height: 1.4;
}

.row {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-top: 4px;
}

.price {
  color: var(--brand);
  font-weight: 700;
  font-variant-numeric: tabular-nums;
}

.price .symbol {
  font-size: 11px;
}

.price .digits {
  font-size: 20px;
  letter-spacing: -0.02em;
}

.category {
  font-size: 11px;
  color: var(--ink-3);
  padding: 2px 8px;
  border: 1px solid var(--line);
  border-radius: 999px;
}
</style>
