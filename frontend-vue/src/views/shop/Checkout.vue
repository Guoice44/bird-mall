<template>
  <div class="shop-page">
    <AppHeader />

    <main class="container">
      <header class="checkout-head">
        <nav class="crumb">
          <router-link to="/">首页</router-link><span>/</span>
          <router-link to="/cart">购物车</router-link><span>/</span><span>确认订单</span>
        </nav>
        <h1>确认订单</h1>
        <div class="steps">
          <span class="step done">1 选择商品</span>
          <span class="line" />
          <span class="step active">2 确认订单</span>
          <span class="line" />
          <span class="step">3 完成支付</span>
        </div>
      </header>

      <div class="checkout-layout">
        <section class="checkout-main">
          <div class="block card">
            <div class="block-head">
              <h3>收货地址</h3>
              <button class="btn btn-sm btn-ghost" type="button" @click="openAddressForm()">+ 新增地址</button>
            </div>

            <div v-if="addresses.length" class="address-list">
              <button
                v-for="address in addresses"
                :key="address.addressId"
                type="button"
                class="address-card"
                :class="{ active: selectedAddressId === address.addressId }"
                @click="selectedAddressId = address.addressId"
              >
                <div class="address-top">
                  <strong>{{ address.receiverName }}</strong>
                  <span>{{ address.receiverPhone }}</span>
                  <span v-if="address.isDefault === 1" class="tag tag-brand">默认</span>
                </div>
                <p>{{ address.receiverAddress }}</p>
                <span class="pick">{{ selectedAddressId === address.addressId ? '已选择' : '选择此地址' }}</span>
              </button>
            </div>

            <div v-else class="address-empty">
              <p>还没有收货地址，先添加一个吧</p>
              <button class="btn btn-sm btn-primary" type="button" @click="openAddressForm()">添加收货地址</button>
            </div>

            <transition name="fade">
              <form v-if="showAddressForm" class="address-form" @submit.prevent="saveAddress">
                <div class="two-col">
                  <label class="field">
                    <span>收货人</span>
                    <input v-model.trim="addressForm.receiverName" placeholder="请输入姓名" />
                  </label>
                  <label class="field">
                    <span>手机号</span>
                    <input v-model.trim="addressForm.receiverPhone" maxlength="11" placeholder="11 位手机号" />
                  </label>
                </div>
                <label class="field">
                  <span>详细地址</span>
                  <textarea v-model.trim="addressForm.receiverAddress" rows="2" placeholder="省市区 + 街道门牌号" />
                </label>
                <label class="inline-check">
                  <input v-model="addressForm.defaultAddress" type="checkbox" />设为默认地址
                </label>
                <div class="form-actions">
                  <button class="btn btn-sm btn-outline" type="button" @click="showAddressForm = false">取消</button>
                  <button class="btn btn-sm btn-primary" type="submit" :disabled="savingAddress">
                    {{ savingAddress ? '保存中…' : '保存地址' }}
                  </button>
                </div>
              </form>
            </transition>
          </div>

          <div class="block card">
            <div class="block-head">
              <h3>商品清单</h3>
              <span class="muted">{{ items.length }} 种 / {{ totalQuantity }} 件</span>
            </div>
            <div class="item-list">
              <div v-for="item in items" :key="item.key" class="item-row">
                <img
                  :src="resolveImage(item.imgUrl, item.productName, item.productId)"
                  :alt="item.productName"
                  @error="setImageFallback($event, item.productName, item.productId)"
                />
                <div class="item-info">
                  <strong>{{ item.productName }}</strong>
                  <span class="store">{{ item.merchantName }}</span>
                </div>
                <span class="item-price">¥{{ money(item.price) }}</span>
                <span class="item-qty">× {{ item.quantity }}</span>
                <span class="item-subtotal">¥{{ money(item.price * item.quantity) }}</span>
              </div>
            </div>
          </div>

          <div class="block card">
            <div class="block-head">
              <h3>支付方式</h3>
            </div>
            <div class="pay-methods">
              <button
                v-for="method in payMethods"
                :key="method.value"
                type="button"
                class="pay-method"
                :class="{ active: payType === method.value }"
                @click="payType = method.value"
              >
                <span class="pay-icon" :class="method.tone">{{ method.icon }}</span>
                <strong>{{ method.label }}</strong>
                <span class="radio" :class="{ checked: payType === method.value }" />
              </button>
            </div>
            <p class="pay-tip">教学演示环境不接入真实支付渠道，提交订单后可点击「模拟支付」完成流程。</p>
          </div>
        </section>

        <aside class="summary card">
          <h3>订单摘要</h3>
          <div class="summary-row">
            <span>商品数量</span>
            <strong>{{ totalQuantity }} 件</strong>
          </div>
          <div class="summary-row">
            <span>商品金额</span>
            <strong>¥{{ money(totalAmount) }}</strong>
          </div>
          <div class="summary-row">
            <span>运费</span>
            <strong>包邮</strong>
          </div>
          <hr class="divider" />
          <div class="summary-total">
            <span>应付总额</span>
            <span class="price price-lg"><span class="symbol">¥</span><span class="digits">{{ money(grandTotal) }}</span></span>
          </div>

          <button class="btn btn-brand btn-block submit-btn" type="button" :disabled="submitting || items.length === 0" @click="submit">
            {{ submitting ? '提交中…' : '提交订单' }}
          </button>
          <p class="summary-tip">提交即表示同意《平台交易服务协议》</p>
        </aside>
      </div>
    </main>

    <AppFooter />

    <PayDialog v-model="showPay" :order-ids="createdOrderIds" :amount="grandTotal" @paid="afterPaid" />
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AppHeader from '../../components/layout/AppHeader.vue'
import AppFooter from '../../components/layout/AppFooter.vue'
import PayDialog from '../../components/common/PayDialog.vue'
import { addressApi, cartApi, orderApi, productApi } from '../../api/shop'
import type { UserAddress } from '../../types'
import { money, resolveImage, setImageFallback } from '../../utils/format'

/**
 * 确认订单页，支持两种进入方式：
 * 1. /checkout?source=cart&cartIds=1,2  —— 购物车结算；
 * 2. /checkout?source=buy&productId=1&quantity=2 —— 立即购买。
 */
const route = useRoute()
const router = useRouter()

interface CheckoutItem {
  key: string
  productId: number
  productName: string
  imgUrl: string
  price: number
  quantity: number
  merchantName: string
}

const items = ref<CheckoutItem[]>([])
const addresses = ref<UserAddress[]>([])
const selectedAddressId = ref<number>(0)
const payType = ref('alipay')
const showAddressForm = ref(false)
const savingAddress = ref(false)
const submitting = ref(false)
const showPay = ref(false)
const createdOrderIds = ref<string[]>([])
const cartIds = ref<number[]>([])

const addressForm = reactive({
  receiverName: '',
  receiverPhone: '',
  receiverAddress: '',
  defaultAddress: true,
})

const payMethods = [
  { value: 'alipay', label: '支付宝', icon: '支', tone: 'ali' },
  { value: 'wechat', label: '微信支付', icon: '微', tone: 'wx' },
]

const totalQuantity = computed(() => items.value.reduce((sum, item) => sum + item.quantity, 0))
const totalAmount = computed(() => items.value.reduce((sum, item) => sum + item.price * item.quantity, 0))
// 平台统一包邮，运费固定为 0（与后端订单金额保持一致，避免前后端金额不一致）
const freight = computed(() => 0)
const grandTotal = computed(() => totalAmount.value + freight.value)

const selectedAddress = computed(() => addresses.value.find((address) => address.addressId === selectedAddressId.value))

async function loadAddresses() {
  addresses.value = await addressApi.list().catch(() => [])
  const defaultAddress = addresses.value.find((address) => address.isDefault === 1)
  selectedAddressId.value = defaultAddress?.addressId || addresses.value[0]?.addressId || 0
}

async function loadItems() {
  const source = String(route.query.source || 'cart')
  if (source === 'buy') {
    const productId = Number(route.query.productId)
    const quantity = Math.max(1, Number(route.query.quantity) || 1)
    const product = await productApi.detail(productId)
    items.value = [
      {
        key: `product-${productId}`,
        productId,
        productName: product.name,
        imgUrl: product.imgUrl,
        price: product.price,
        quantity,
        merchantName: product.merchantName || '小鸟购物系统自营',
      },
    ]
    return
  }
  const ids = String(route.query.cartIds || '')
    .split(',')
    .map((value) => Number(value))
    .filter((value) => value > 0)
  cartIds.value = ids
  const carts = await cartApi.list()
  const chosen = carts.filter((item) => ids.includes(item.cartId) && item.available)
  items.value = chosen.map((item) => ({
    key: `cart-${item.cartId}`,
    productId: item.productId,
    productName: item.productName,
    imgUrl: item.imgUrl,
    price: item.price,
    quantity: item.quantity,
    merchantName: item.merchantName,
  }))
}

function openAddressForm() {
  addressForm.receiverName = ''
  addressForm.receiverPhone = ''
  addressForm.receiverAddress = ''
  addressForm.defaultAddress = true
  showAddressForm.value = true
}

async function saveAddress() {
  if (!addressForm.receiverName || !addressForm.receiverPhone || !addressForm.receiverAddress) {
    ElMessage.warning('请填写完整的收货信息')
    return
  }
  if (!/^1[3-9]\d{9}$/.test(addressForm.receiverPhone)) {
    ElMessage.warning('手机号格式不正确')
    return
  }
  savingAddress.value = true
  try {
    await addressApi.add({
      receiverName: addressForm.receiverName,
      receiverPhone: addressForm.receiverPhone,
      receiverAddress: addressForm.receiverAddress,
      isDefault: addressForm.defaultAddress ? 1 : 0,
    })
    await loadAddresses()
    showAddressForm.value = false
    ElMessage.success('收货地址已保存')
  } catch {
    /* 错误提示由 http 层处理 */
  } finally {
    savingAddress.value = false
  }
}

async function submit() {
  if (items.value.length === 0) {
    ElMessage.warning('没有可结算的商品')
    return
  }
  if (!selectedAddress.value) {
    ElMessage.warning('请先选择收货地址')
    return
  }
  submitting.value = true
  try {
    const payload = {
      receiverName: selectedAddress.value.receiverName,
      receiverPhone: selectedAddress.value.receiverPhone,
      receiverAddress: selectedAddress.value.receiverAddress,
    }
    const orders = String(route.query.source || 'cart') === 'buy'
      ? [
          await orderApi.create({
            productId: items.value[0].productId,
            quantity: items.value[0].quantity,
            ...payload,
          }),
        ]
      : await orderApi.createFromCart({ cartIds: cartIds.value, ...payload })

    createdOrderIds.value = orders.map((order) => order.orderId)
    window.dispatchEvent(new CustomEvent('cart-updated'))
    showPay.value = true
  } catch {
    /* 错误提示由 http 层处理 */
  } finally {
    submitting.value = false
  }
}

function afterPaid() {
  router.push('/orders')
}

onMounted(async () => {
  await Promise.all([loadAddresses(), loadItems()])
})
</script>

<style scoped>
.shop-page {
  min-height: 100vh;
}

.checkout-head {
  display: grid;
  grid-template-columns: 1fr auto;
  align-items: end;
  gap: 12px;
  padding: 8px 0 24px;
  border-bottom: 1px solid var(--line);
}

.crumb {
  grid-column: 1 / -1;
  display: flex;
  gap: 8px;
  font-size: 12px;
  color: var(--ink-3);
}

.crumb a:hover {
  color: var(--brand);
}

.checkout-head h1 {
  margin-top: 8px;
  font-family: var(--font-display);
  font-size: 32px;
  letter-spacing: 0.04em;
}

.steps {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 12px;
  color: var(--ink-3);
}

.step.done {
  color: var(--ink-2);
}

.step.active {
  color: var(--brand);
  font-weight: 600;
}

.line {
  width: 24px;
  height: 1px;
  background: var(--line-strong);
}

.checkout-layout {
  display: grid;
  grid-template-columns: 1fr 340px;
  gap: 24px;
  margin-top: 28px;
  align-items: start;
}

.checkout-main {
  display: flex;
  flex-direction: column;
  gap: 18px;
  min-width: 0;
}

.block {
  padding: 22px 24px;
}

.block-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.block-head h3 {
  font-size: 16px;
}

.address-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 12px;
}

.address-card {
  position: relative;
  padding: 16px;
  border: 1px solid var(--line);
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.035);
  text-align: left;
  color: var(--ink);
  cursor: pointer;
  transition: border-color 0.2s ease, box-shadow 0.2s ease, background 0.2s ease;
}

.address-card.active {
  border-color: rgba(169, 210, 255, 0.6);
  background: rgba(169, 210, 255, 0.06);
  box-shadow: 0 0 0 3px rgba(90, 150, 255, 0.1);
}

.address-top {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
}

.address-top p {
  margin: 0;
}

.address-card > p {
  margin-top: 8px;
  font-size: 12px;
  line-height: 1.7;
  color: var(--ink-3);
}

.pick {
  position: absolute;
  right: 14px;
  bottom: 12px;
  font-size: 11px;
  color: var(--brand);
}

.address-empty {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 12px;
  padding: 18px;
  border: 1px dashed var(--line-strong);
  border-radius: 14px;
  font-size: 13px;
  color: var(--ink-3);
}

.address-form {
  margin-top: 18px;
  padding: 18px;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.035);
  border: 1px solid var(--line);
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.two-col {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.field textarea {
  resize: vertical;
}

.inline-check {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: var(--ink-2);
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.item-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.item-row {
  display: grid;
  grid-template-columns: 64px 1fr 90px 70px 100px;
  align-items: center;
  gap: 14px;
  padding-bottom: 12px;
  border-bottom: 1px dashed var(--line);
  font-size: 12px;
}

.item-row:last-child {
  border-bottom: 0;
  padding-bottom: 0;
}

.item-row img {
  width: 64px;
  height: 64px;
  border-radius: 10px;
  object-fit: cover;
  background: var(--bg-deep);
}

.item-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
}

.item-info strong {
  font-size: 13px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.store {
  font-size: 11px;
  color: var(--ink-3);
}

.item-price,
.item-qty,
.item-subtotal {
  color: var(--ink-2);
  text-align: right;
}

.item-subtotal {
  color: var(--brand);
  font-weight: 600;
}

.pay-methods {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.pay-method {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px;
  border: 1px solid var(--line);
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.035);
  color: var(--ink);
  cursor: pointer;
  text-align: left;
  transition: border-color 0.2s ease, box-shadow 0.2s ease, background 0.2s ease;
}

.pay-method.active {
  border-color: rgba(169, 210, 255, 0.6);
  background: rgba(169, 210, 255, 0.06);
  box-shadow: 0 0 0 3px rgba(90, 150, 255, 0.1);
}

.pay-icon {
  width: 32px;
  height: 32px;
  display: grid;
  place-items: center;
  border-radius: 9px;
  font-size: 13px;
  font-weight: 700;
}

.pay-icon.ali {
  background: rgba(22, 119, 255, 0.14);
  color: #7db4ff;
}

.pay-icon.wx {
  background: rgba(26, 173, 25, 0.12);
  color: #7fe0a1;
}

.pay-method strong {
  font-size: 13px;
}

.radio {
  width: 16px;
  height: 16px;
  margin-left: auto;
  border-radius: 50%;
  border: 1px solid var(--line-strong);
}

.radio.checked {
  border-color: var(--brand);
  background: radial-gradient(circle at center, #a9d2ff 0 45%, #0a0f17 50% 100%);
}

.pay-tip {
  margin-top: 12px;
  font-size: 11px;
  color: var(--ink-3);
  line-height: 1.7;
}

.summary {
  position: sticky;
  top: 96px;
  padding: 24px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.summary h3 {
  font-size: 16px;
  margin-bottom: 4px;
}

.summary-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 12px;
  color: var(--ink-3);
}

.summary-row strong {
  color: var(--ink);
  font-weight: 500;
}

.summary-total {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  font-size: 12px;
  color: var(--ink-3);
}

.submit-btn {
  margin-top: 10px;
  height: 50px;
  font-size: 15px;
}

.summary-tip {
  text-align: center;
  font-size: 11px;
  color: var(--ink-3);
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

@media (max-width: 1080px) {
  .checkout-layout {
    grid-template-columns: 1fr;
  }

  .summary {
    position: static;
  }
}

@media (max-width: 680px) {
  .steps {
    display: none;
  }

  .item-row {
    grid-template-columns: 56px 1fr auto;
  }

  .item-qty,
  .item-price {
    display: none;
  }

  .pay-methods,
  .two-col {
    grid-template-columns: 1fr;
  }
}
</style>
