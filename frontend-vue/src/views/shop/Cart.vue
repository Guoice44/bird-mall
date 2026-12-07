<template>
  <div class="shop-page">
    <AppHeader />

    <main class="container">
      <header class="cart-head">
        <div>
          <nav class="crumb">
            <router-link to="/">首页</router-link><span>/</span><span>购物车</span>
          </nav>
          <h1>购物车 <small>{{ items.length }} 种商品</small></h1>
        </div>
        <router-link to="/products" class="link-more">继续逛 →</router-link>
      </header>

      <template v-if="items.length">
        <div class="cart-toolbar">
          <button class="check" type="button" :class="{ checked: allChecked }" @click="toggleAll">
            <span class="box" />全选
          </button>
          <span class="muted">已选 {{ selected.length }} 件 · {{ selectedQuantity }} 件商品</span>
          <button class="link-danger" type="button" :disabled="selected.length === 0" @click="removeSelected">删除选中</button>
        </div>

        <div class="cart-list">
          <div
            v-for="item in items"
            :key="item.cartId"
            class="cart-row card"
            :class="{ disabled: !item.available }"
          >
            <button class="check single" type="button" :class="{ checked: isChecked(item) }" :disabled="!item.available" @click="toggle(item)">
              <span class="box" />
            </button>

            <router-link :to="`/product/${item.productId}`" class="thumb">
              <img
                :src="resolveImage(item.imgUrl, item.productName, item.productId)"
                :alt="item.productName"
                @error="setImageFallback($event, item.productName, item.productId)"
              />
            </router-link>

            <div class="info">
              <span class="store">{{ item.merchantName }}</span>
              <router-link :to="`/product/${item.productId}`" class="name">{{ item.productName }}</router-link>
              <span v-if="!item.available" class="warn">{{ item.unavailableReason || '暂不可购买' }}</span>
              <span v-else class="stock">库存 {{ item.stock }} 件</span>
            </div>

            <div class="unit">
              <span class="muted">单价</span>
              <span class="price price-sm"><span class="symbol">¥</span><span class="digits">{{ money(item.price) }}</span></span>
            </div>

            <div class="stepper">
              <button type="button" :disabled="item.quantity <= 1" @click="changeQuantity(item, item.quantity - 1)">−</button>
              <input v-model.number="draftQuantities[item.cartId]" type="number" min="1" :max="item.stock" @change="commitQuantity(item)" />
              <button type="button" :disabled="item.quantity >= item.stock" @click="changeQuantity(item, item.quantity + 1)">+</button>
            </div>

            <div class="subtotal">
              <span class="muted">小计</span>
              <span class="price"><span class="symbol">¥</span><span class="digits">{{ money(item.price * item.quantity) }}</span></span>
            </div>

            <button class="remove" type="button" aria-label="移除" @click="removeItem(item)">×</button>
          </div>
        </div>

        <div class="cart-foot">
          <div class="foot-left">
            <button class="check" type="button" :class="{ checked: allChecked }" @click="toggleAll">
              <span class="box" />全选
            </button>
            <button class="link-danger" type="button" :disabled="selected.length === 0" @click="removeSelected">删除选中</button>
          </div>
          <div class="foot-right">
            <div class="summary">
              <span>合计（{{ selectedQuantity }} 件）</span>
              <span class="price price-lg"><span class="symbol">¥</span><span class="digits">{{ money(totalAmount) }}</span></span>
            </div>
            <button class="btn btn-brand checkout-btn" type="button" :disabled="selected.length === 0" @click="checkout">
              去结算
            </button>
          </div>
        </div>
      </template>

      <EmptyState
        v-else
        title="购物车还是空的"
        description="挑几件喜欢的东西放进来吧，加入购物车的商品会保存在你的账号里"
        action-text="去逛逛"
        mark="🛍"
        @action="router.push('/products')"
      />
    </main>

    <AppFooter />
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import AppHeader from '../../components/layout/AppHeader.vue'
import AppFooter from '../../components/layout/AppFooter.vue'
import EmptyState from '../../components/common/EmptyState.vue'
import { cartApi } from '../../api/shop'
import type { CartItem } from '../../types'
import { money, resolveImage, setImageFallback } from '../../utils/format'

/**
 * 购物车页：
 * - 支持单选/全选、数量增减（同步后端校验库存）、删除；
 * - 底部结算栏固定在内容区底部，金额随选择实时计算。
 */
const router = useRouter()
const items = ref<CartItem[]>([])
const selectedIds = ref<number[]>([])
const draftQuantities = reactive<Record<number, number>>({})
const loading = ref(true)

async function loadCart() {
  loading.value = true
  try {
    items.value = await cartApi.list()
    // 默认选中所有可购买的条目
    selectedIds.value = items.value.filter((item) => item.available).map((item) => item.cartId)
    items.value.forEach((item) => {
      draftQuantities[item.cartId] = item.quantity
    })
  } catch {
    items.value = []
  } finally {
    loading.value = false
  }
}

const selected = computed(() => items.value.filter((item) => selectedIds.value.includes(item.cartId)))

const selectedQuantity = computed(() => selected.value.reduce((sum, item) => sum + item.quantity, 0))

const totalAmount = computed(() => selected.value.reduce((sum, item) => sum + item.price * item.quantity, 0))

const allChecked = computed({
  get: () => items.value.length > 0 && selectedIds.value.length === items.value.filter((item) => item.available).length,
  set: (value: boolean) => {
    selectedIds.value = value ? items.value.filter((item) => item.available).map((item) => item.cartId) : []
  },
})

function isChecked(item: CartItem): boolean {
  return selectedIds.value.includes(item.cartId)
}

function toggle(item: CartItem) {
  if (!item.available) {
    return
  }
  selectedIds.value = isChecked(item)
    ? selectedIds.value.filter((id) => id !== item.cartId)
    : [...selectedIds.value, item.cartId]
}

function toggleAll() {
  allChecked.value = !allChecked.value
}

async function changeQuantity(item: CartItem, quantity: number) {
  if (quantity < 1 || quantity > item.stock) {
    return
  }
  try {
    await cartApi.update(item.cartId, quantity)
    item.quantity = quantity
    draftQuantities[item.cartId] = quantity
    window.dispatchEvent(new CustomEvent('cart-updated'))
  } catch {
    draftQuantities[item.cartId] = item.quantity
  }
}

async function commitQuantity(item: CartItem) {
  const value = Math.min(Math.max(Number(draftQuantities[item.cartId]) || 1, 1), item.stock)
  if (value === item.quantity) {
    draftQuantities[item.cartId] = value
    return
  }
  await changeQuantity(item, value)
}

async function removeItem(item: CartItem) {
  try {
    await ElMessageBox.confirm(`确认将「${item.productName}」移出购物车？`, '移出购物车', {
      confirmButtonText: '移出',
      cancelButtonText: '保留',
      type: 'warning',
    })
  } catch {
    return
  }
  await cartApi.remove(item.cartId)
  items.value = items.value.filter((row) => row.cartId !== item.cartId)
  selectedIds.value = selectedIds.value.filter((id) => id !== item.cartId)
  window.dispatchEvent(new CustomEvent('cart-updated'))
  ElMessage.success('已移出购物车')
}

async function removeSelected() {
  if (selected.value.length === 0) {
    return
  }
  try {
    await ElMessageBox.confirm(`确认删除选中的 ${selected.value.length} 件商品？`, '批量删除', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning',
    })
  } catch {
    return
  }
  const targets = selected.value.map((item) => item.cartId)
  await Promise.all(targets.map((cartId) => cartApi.remove(cartId)))
  items.value = items.value.filter((item) => !targets.includes(item.cartId))
  selectedIds.value = []
  window.dispatchEvent(new CustomEvent('cart-updated'))
  ElMessage.success('已删除选中商品')
}

function checkout() {
  if (selected.value.length === 0) {
    ElMessage.warning('请先选择要结算的商品')
    return
  }
  router.push({ path: '/checkout', query: { source: 'cart', cartIds: selected.value.map((item) => item.cartId).join(',') } })
}

onMounted(loadCart)
</script>

<style scoped>
.shop-page {
  min-height: 100vh;
}

.cart-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  padding: 8px 0 24px;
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

.cart-head h1 {
  margin-top: 10px;
  font-family: var(--font-display);
  font-size: 32px;
  letter-spacing: 0.04em;
}

.cart-head h1 small {
  margin-left: 10px;
  font-family: var(--font-sans);
  font-size: 12px;
  font-weight: 400;
  color: var(--ink-3);
  letter-spacing: 0.04em;
}

.cart-toolbar {
  display: flex;
  align-items: center;
  gap: 18px;
  padding: 18px 4px;
  font-size: 12px;
}

.cart-toolbar .muted {
  margin-right: auto;
}

.check {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  border: 0;
  background: transparent;
  font-size: 12px;
  color: var(--ink-2);
  cursor: pointer;
}

.check .box {
  width: 16px;
  height: 16px;
  border-radius: 50%;
  border: 1px solid var(--line-strong);
  background: rgba(255, 255, 255, 0.04);
  position: relative;
  transition: all 0.18s ease;
}

.check.checked .box {
  border-color: #ffffff;
  background: #ffffff;
}

.check.checked .box::after {
  content: '✓';
  position: absolute;
  inset: 0;
  display: grid;
  place-items: center;
  color: #05070b;
  font-size: 10px;
}

.check:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.link-danger {
  border: 0;
  background: transparent;
  color: var(--ink-3);
  font-size: 12px;
  cursor: pointer;
}

.link-danger:hover:not(:disabled) {
  color: var(--brand);
}

.link-danger:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.cart-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.cart-row {
  display: grid;
  grid-template-columns: 32px 92px 1fr 110px 128px 120px 32px;
  align-items: center;
  gap: 16px;
  padding: 16px 18px;
  transition: border-color 0.2s ease;
}

.cart-row:hover {
  border-color: var(--line-strong);
}

.cart-row.disabled {
  opacity: 0.62;
}

.thumb {
  width: 92px;
  height: 92px;
  border-radius: 12px;
  overflow: hidden;
  background: var(--bg-deep);
}

.thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.info {
  display: flex;
  flex-direction: column;
  gap: 6px;
  min-width: 0;
}

.store {
  font-size: 11px;
  letter-spacing: 0.08em;
  color: var(--ink-3);
}

.name {
  font-size: 15px;
  font-weight: 600;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.name:hover {
  color: var(--brand);
}

.stock {
  font-size: 11px;
  color: var(--ink-3);
}

.warn {
  font-size: 11px;
  color: #a97636;
}

.unit,
.subtotal {
  display: flex;
  flex-direction: column;
  gap: 4px;
  font-size: 11px;
}

.stepper {
  display: inline-flex;
  align-items: center;
  justify-self: start;
  height: 34px;
  border: 1px solid var(--line);
  border-radius: 999px;
  overflow: hidden;
  background: rgba(255, 255, 255, 0.04);
}

.stepper button {
  width: 32px;
  height: 34px;
  border: 0;
  background: transparent;
  color: var(--ink-2);
  cursor: pointer;
}

.stepper button:disabled {
  color: var(--ink-4);
  cursor: not-allowed;
}

.stepper input {
  width: 46px;
  height: 34px;
  border: 0;
  border-left: 1px solid var(--line);
  border-right: 1px solid var(--line);
  background: transparent;
  color: var(--ink);
  text-align: center;
  outline: none;
}

.remove {
  width: 30px;
  height: 30px;
  border: 0;
  border-radius: 50%;
  background: transparent;
  color: var(--ink-3);
  font-size: 18px;
  cursor: pointer;
  transition: background 0.18s ease, color 0.18s ease;
}

.remove:hover {
  background: var(--bg-deep);
  color: var(--brand);
}

.cart-foot {
  position: sticky;
  bottom: 16px;
  z-index: 20;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  margin-top: 26px;
  padding: 16px 22px;
  border-radius: 18px;
  background: rgba(8, 12, 20, 0.88);
  border: 1px solid var(--line);
  box-shadow: var(--shadow-md);
  backdrop-filter: blur(18px);
}

.foot-left {
  display: flex;
  align-items: center;
  gap: 22px;
}

.foot-right {
  display: flex;
  align-items: center;
  gap: 22px;
}

.summary {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4px;
  font-size: 12px;
  color: var(--ink-3);
}

.checkout-btn {
  height: 48px;
  padding: 0 40px;
  font-size: 15px;
}

@media (max-width: 1080px) {
  .cart-row {
    grid-template-columns: 28px 80px 1fr 100px;
    grid-template-areas:
      'check thumb info info'
      'check thumb qty subtotal';
    row-gap: 12px;
  }

  .cart-row .check {
    grid-area: check;
  }

  .thumb {
    grid-area: thumb;
    width: 80px;
    height: 80px;
  }

  .info {
    grid-area: info;
  }

  .unit {
    display: none;
  }

  .stepper {
    grid-area: qty;
  }

  .subtotal {
    grid-area: subtotal;
    align-items: flex-start;
  }

  .remove {
    position: absolute;
    right: 12px;
    top: 12px;
  }

  .cart-row {
    position: relative;
  }
}

@media (max-width: 620px) {
  .cart-foot {
    flex-direction: column;
    align-items: stretch;
  }

  .foot-right {
    justify-content: space-between;
  }

  .checkout-btn {
    flex: 1;
  }
}
</style>
