<template>
  <div class="shop-page">
    <AppHeader />

    <main class="container">
      <header class="orders-head">
        <div>
          <nav class="crumb">
            <router-link to="/">首页</router-link><span>/</span><span>我的订单</span>
          </nav>
          <h1>我的订单 <small>{{ total }} 笔</small></h1>
        </div>
        <div class="head-tip">商家发货后可在订单详情查看物流单号</div>
      </header>

      <div class="status-tabs">
        <button
          v-for="tab in tabs"
          :key="tab.value ?? 'all'"
          type="button"
          :class="{ active: activeStatus === tab.value }"
          @click="selectStatus(tab.value)"
        >
          {{ tab.label }}
        </button>
      </div>

      <div v-if="loading" class="order-list">
        <div v-for="i in 2" :key="i" class="skeleton order-skeleton" />
      </div>

      <template v-else-if="orders.length">
        <div class="order-list">
          <article v-for="order in orders" :key="order.orderId" class="order card">
            <header class="order-head">
              <div class="order-meta">
                <span class="order-no">订单号 {{ order.orderId }}</span>
                <span class="muted">{{ formatDate(order.createTime) }}</span>
                <span class="store">{{ order.merchantName }}</span>
              </div>
              <span class="status" :class="`status-${order.status}`">{{ orderStatusText(order.status) }}</span>
            </header>

            <div class="order-items">
              <div v-for="item in order.items" :key="item.itemId" class="order-item">
                <router-link :to="`/product/${item.productId}`" class="thumb">
                  <img
                    :src="resolveImage(item.productImg, item.productName, item.productId)"
                    :alt="item.productName"
                    @error="setImageFallback($event, item.productName, item.productId)"
                  />
                </router-link>
                <div class="item-info">
                  <router-link :to="`/product/${item.productId}`" class="name">{{ item.productName }}</router-link>
                  <span class="muted">¥{{ money(item.price) }} × {{ item.quantity }}</span>
                </div>
                <span class="item-total">¥{{ money(item.totalPrice) }}</span>
              </div>
            </div>

            <footer class="order-foot">
              <div class="receiver">
                <span>收货信息：{{ order.receiverName }} {{ order.receiverPhone }}</span>
                <span class="muted">{{ order.receiverAddress }}</span>
                <span v-if="order.logisticsNo" class="logistics">
                  物流单号 {{ order.logisticsNo }}
                </span>
              </div>

              <div class="amount">
                共 {{ order.itemCount || 0 }} 件 · 实付
                <span class="price"><span class="symbol">¥</span><span class="digits">{{ money(order.payAmount) }}</span></span>
              </div>

              <div class="actions">
                <a v-if="order.logisticsNo" class="btn btn-ghost btn-sm" :href="cainiaoUrl(order.logisticsNo)" target="_blank" rel="noopener">查看物流</a>
                <button v-if="order.status === 0" class="btn btn-brand btn-sm" type="button" @click="openPay(order)">立即支付</button>
                <button v-if="order.status === 0 || order.status === 1" class="btn btn-outline btn-sm" type="button" @click="cancel(order)">取消订单</button>
                <button v-if="order.status === 1 || order.status === 2" class="btn btn-outline btn-sm" type="button" @click="applyRefund(order)">申请退款</button>
                <button v-if="order.status === 2" class="btn btn-primary btn-sm" type="button" @click="confirmReceipt(order)">确认收货</button>
                <button class="btn btn-ghost btn-sm" type="button" @click="buyAgain(order)">再次购买</button>
              </div>
            </footer>
          </article>
        </div>

        <PagerBar :page-num="pageNum" :page-size="pageSize" :total="total" @change="changePage" />
      </template>

      <EmptyState
        v-else
        title="还没有相关订单"
        description="下单后可在这里查看支付、发货、物流与售后进度"
        action-text="去逛逛"
        mark="📦"
        @action="router.push('/products')"
      />
    </main>

    <AppFooter />

    <PayDialog v-model="showPay" :order-ids="payOrderIds" :amount="payAmount" @paid="onPaid" />

  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import AppHeader from '../../components/layout/AppHeader.vue'
import AppFooter from '../../components/layout/AppFooter.vue'
import EmptyState from '../../components/common/EmptyState.vue'
import PagerBar from '../../components/common/PagerBar.vue'
import PayDialog from '../../components/common/PayDialog.vue'
import { cartApi, orderApi } from '../../api/shop'
import type { Order } from '../../types'
import { formatDate, money, orderStatusText, resolveImage, setImageFallback } from '../../utils/format'

/**
 * 我的订单：按状态筛选、支付、取消、确认收货、申请退款、再次购买。
 */
const router = useRouter()
const orders = ref<Order[]>([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = 5
const activeStatus = ref<number | undefined>(undefined)
const loading = ref(true)
const showPay = ref(false)
const payOrderIds = ref<string[]>([])
const payAmount = ref(0)

/** 跳转菜鸟裹裹 H5 查询页（由用户在浏览器里完成查询） */
function cainiaoUrl(waybillNo: string): string {
  return `https://page.cainiao.com/guoguo/app-myexpress-taobao/express-detail.html?mailNo=${encodeURIComponent(waybillNo)}&cpCode=`
}

async function loadOrders() {
  loading.value = true
  try {
    const page = await orderApi.list({ status: activeStatus.value, pageNum: pageNum.value, pageSize })
    orders.value = page.list
    total.value = page.total
  } catch {
    orders.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function selectStatus(status: number | undefined) {
  activeStatus.value = status
  pageNum.value = 1
  loadOrders()
}

function changePage(page: number) {
  pageNum.value = page
  loadOrders()
}

function openPay(order: Order) {
  payOrderIds.value = [order.orderId]
  payAmount.value = Number(order.payAmount)
  showPay.value = true
}

function onPaid() {
  loadOrders()
  window.dispatchEvent(new CustomEvent('cart-updated'))
}

async function cancel(order: Order) {
  try {
    await ElMessageBox.confirm(
      order.status === 1 ? '订单已支付，取消后将按原支付方式退回（模拟退款），确认继续？' : '确认取消该订单？',
      '取消订单',
      { confirmButtonText: '取消订单', cancelButtonText: '再想想', type: 'warning' },
    )
  } catch {
    return
  }
  try {
    await orderApi.cancel(order.orderId)
    ElMessage.success('订单已取消')
    loadOrders()
  } catch {
    /* 错误提示由 http 层处理 */
  }
}

async function confirmReceipt(order: Order) {
  try {
    await ElMessageBox.confirm('请确认已收到商品，确认后订单将标记为已完成', '确认收货', {
      confirmButtonText: '确认收货',
      cancelButtonText: '还没收到',
      type: 'info',
    })
  } catch {
    return
  }
  try {
    await orderApi.confirmReceipt(order.orderId)
    ElMessage.success('已确认收货')
    loadOrders()
  } catch {
    /* ignore */
  }
}

async function applyRefund(order: Order) {
  let reason = ''
  try {
    const result = await ElMessageBox.prompt('请说明退款原因，便于商家与平台尽快处理', '申请退款', {
      confirmButtonText: '提交申请',
      cancelButtonText: '取消',
      inputPlaceholder: '例如：商品与描述不符 / 尺码不合适 / 不想要了',
      inputValidator: (value: string) => (value && value.trim().length >= 3 ? true : '请至少填写 3 个字的退款原因'),
    })
    reason = result.value
  } catch {
    return
  }
  try {
    await orderApi.refund(order.orderId, reason)
    ElMessage.success('退款申请已提交，请等待审核')
    loadOrders()
  } catch {
    /* ignore */
  }
}

async function buyAgain(order: Order) {
  const first = order.items && order.items.length > 0 ? order.items[0] : null
  if (!first) {
    router.push('/products')
    return
  }
  try {
    await cartApi.add(first.productId, first.quantity)
    window.dispatchEvent(new CustomEvent('cart-updated'))
    ElMessage.success('已加入购物车')
    router.push('/cart')
  } catch {
    /* ignore */
  }
}

onMounted(loadOrders)
</script>

<style scoped>
.shop-page {
  min-height: 100vh;
}

.orders-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  padding: 8px 0 22px;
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

.orders-head h1 {
  margin-top: 10px;
  font-family: var(--font-display);
  font-size: 32px;
  letter-spacing: 0.04em;
}

.orders-head h1 small {
  margin-left: 10px;
  font-family: var(--font-sans);
  font-size: 12px;
  color: var(--ink-3);
  font-weight: 400;
}

.head-tip {
  font-size: 12px;
  color: var(--ink-3);
}

.status-tabs {
  display: flex;
  gap: 6px;
  padding: 18px 0;
  overflow-x: auto;
}

.status-tabs button {
  padding: 8px 18px;
  border: 1px solid var(--line);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.035);
  font-size: 12px;
  color: var(--ink-2);
  cursor: pointer;
  white-space: nowrap;
  transition: all 0.18s ease;
}

.status-tabs button.active {
  background: #ffffff;
  border-color: #ffffff;
  color: #05070b;
}

.order-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.order {
  overflow: hidden;
}

.order-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 14px 22px;
  background: rgba(255, 255, 255, 0.035);
  border-bottom: 1px solid var(--line);
  font-size: 12px;
}

.order-meta {
  display: flex;
  align-items: center;
  gap: 14px;
  color: var(--ink-2);
  flex-wrap: wrap;
}

.order-no {
  letter-spacing: 0.04em;
  color: var(--ink);
}

.store {
  padding: 2px 8px;
  border-radius: 6px;
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid var(--line);
  color: var(--ink-3);
}

.status {
  padding: 3px 10px;
  border-radius: 999px;
  font-size: 12px;
  background: var(--bg-deep);
  color: var(--ink-2);
  white-space: nowrap;
}

.status-0 {
  background: rgba(255, 90, 90, 0.12);
  color: #ffb4b4;
}

.status-1 {
  background: rgba(255, 190, 90, 0.12);
  color: #ffcf8a;
}

.status-2 {
  background: rgba(127, 224, 176, 0.1);
  color: #7fe0b0;
}

.status-3 {
  background: rgba(255, 255, 255, 0.08);
  color: var(--ink-2);
}

.status-4 {
  background: rgba(255, 255, 255, 0.05);
  color: var(--ink-3);
}

.order-items {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 18px 22px;
}

.order-item {
  display: grid;
  grid-template-columns: 64px 1fr 100px;
  align-items: center;
  gap: 14px;
}

.thumb {
  width: 64px;
  height: 64px;
  border-radius: 10px;
  overflow: hidden;
  background: var(--bg-deep);
}

.thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.item-info {
  display: flex;
  flex-direction: column;
  gap: 5px;
  min-width: 0;
}

.name {
  font-size: 14px;
  font-weight: 600;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.name:hover {
  color: var(--brand);
}

.item-total {
  text-align: right;
  font-size: 13px;
  color: var(--ink);
}

.order-foot {
  display: grid;
  grid-template-columns: 1.2fr auto auto;
  gap: 18px;
  align-items: center;
  padding: 16px 22px;
  border-top: 1px dashed var(--line);
}

.receiver {
  display: flex;
  flex-direction: column;
  gap: 4px;
  font-size: 11px;
  color: var(--ink-2);
  min-width: 0;
}

.logistics {
  color: var(--success);
}

.amount {
  font-size: 12px;
  color: var(--ink-3);
  white-space: nowrap;
}

.actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  justify-content: flex-end;
}

.order-skeleton {
  height: 180px;
  border-radius: var(--radius);
}

@media (max-width: 860px) {
  .order-foot {
    grid-template-columns: 1fr;
    gap: 12px;
  }

  .actions {
    justify-content: flex-start;
  }
}

</style>
