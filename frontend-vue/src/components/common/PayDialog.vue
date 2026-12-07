<template>
  <Teleport to="body">
    <transition name="pay-fade">
      <div v-if="modelValue" class="pay-mask" @click.self="close">
        <div class="pay-panel" role="dialog" aria-modal="true" aria-label="收银台">
          <header class="pay-head">
            <div>
              <span class="eyebrow">CHECKOUT</span>
              <h2>收银台</h2>
            </div>
            <button class="close" type="button" aria-label="关闭" @click="close">×</button>
          </header>

          <div class="amount">
            <span class="label">应付金额</span>
            <span class="price price-lg">
              <span class="symbol">¥</span>
              <span class="digits">{{ money(amount) }}</span>
            </span>
            <span class="hint">{{ orderIds.length }} 笔订单 · {{ orderIds.length }} 个包裹</span>
          </div>

          <div class="methods">
            <button
              v-for="item in methods"
              :key="item.value"
              type="button"
              class="method"
              :class="{ active: payType === item.value }"
              @click="payType = item.value"
            >
              <span class="method-icon" :class="item.tone">{{ item.icon }}</span>
              <span class="method-text">
                <strong>{{ item.label }}</strong>
                <small>{{ item.desc }}</small>
              </span>
              <span class="radio" :class="{ checked: payType === item.value }" />
            </button>
          </div>

          <div class="qr-area">
            <div class="qr" aria-hidden="true">
              <span v-for="(cell, index) in qrCells" :key="index" :class="{ on: cell }" />
            </div>
            <div class="qr-tip">
              <strong>扫码支付（模拟）</strong>
              <p>教学演示环境不接入真实支付渠道，点击下方按钮即可完成支付流程。</p>
              <span class="order-line">订单号 {{ orderIds[0] || '—' }}</span>
            </div>
          </div>

          <footer class="pay-foot">
            <button class="btn btn-outline" type="button" @click="close">稍后支付</button>
            <button class="btn btn-brand" type="button" :disabled="paying" @click="confirmPay">
              {{ paying ? '支付中…' : '模拟支付完成' }}
            </button>
          </footer>
        </div>
      </div>
    </transition>
  </Teleport>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { payApi } from '../../api/shop'
import { money } from '../../utils/format'

/**
 * 收银台弹窗：支持单个/多个订单一次性支付。
 * 支付成功后派发 cart-updated 与 paid 事件，父组件据此刷新订单列表。
 */
const props = defineProps<{
  modelValue: boolean
  orderIds: string[]
  amount: number
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  paid: []
}>()

const methods = [
  { value: 'alipay', label: '支付宝', desc: '推荐使用，秒级到账', icon: '支', tone: 'ali' },
  { value: 'wechat', label: '微信支付', desc: '微信扫码完成付款', icon: '微', tone: 'wx' },
]

const payType = ref('alipay')
const paying = ref(false)

watch(
  () => props.modelValue,
  (value) => {
    if (value) {
      payType.value = 'alipay'
    }
  },
)

/** 用订单号生成稳定的二维码图案，纯装饰 */
const qrCells = computed(() => {
  const seed = (props.orderIds[0] || 'bird').split('').reduce((sum, char) => sum + char.charCodeAt(0), 0)
  const cells: boolean[] = []
  for (let i = 0; i < 169; i += 1) {
    const x = i % 13
    const y = Math.floor(i / 13)
    const corner = (x < 3 && y < 3) || (x > 9 && y < 3) || (x < 3 && y > 9)
    cells.push(corner ? true : (seed * (i + 3)) % 7 < 3)
  }
  return cells
})

function close() {
  if (paying.value) {
    return
  }
  emit('update:modelValue', false)
}

async function confirmPay() {
  if (props.orderIds.length === 0) {
    ElMessage.warning('没有需要支付的订单')
    return
  }
  paying.value = true
  try {
    await payApi.payOrders(props.orderIds, payType.value)
    ElMessage.success('支付成功，商家将尽快发货')
    emit('paid')
    emit('update:modelValue', false)
  } catch {
    /* 错误提示由 http 层处理 */
  } finally {
    paying.value = false
  }
}
</script>

<style scoped>
.pay-mask {
  position: fixed;
  inset: 0;
  z-index: 120;
  display: grid;
  place-items: center;
  padding: 24px;
  background: rgba(0, 0, 0, 0.66);
  backdrop-filter: blur(10px);
}

.pay-panel {
  width: min(520px, 100%);
  max-height: 92vh;
  overflow-y: auto;
  border-radius: 24px;
  background: #0b111a;
  border: 1px solid var(--line);
  box-shadow: 0 40px 90px rgba(0, 0, 0, 0.6);
  padding: 26px 28px 24px;
}

.pay-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
}

.eyebrow {
  font-size: 10px;
  letter-spacing: 0.22em;
  color: var(--ink-3);
}

.pay-head h2 {
  margin-top: 4px;
  font-family: var(--font-display);
  font-size: 26px;
  letter-spacing: 0.06em;
}

.close {
  width: 34px;
  height: 34px;
  border: 1px solid var(--line);
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.04);
  font-size: 20px;
  line-height: 1;
  color: var(--ink-3);
  cursor: pointer;
  transition: all 0.18s ease;
}

.close:hover {
  color: var(--ink);
  border-color: var(--line-strong);
  background: rgba(255, 255, 255, 0.08);
}

.amount {
  margin-top: 18px;
  padding: 20px 24px;
  border-radius: 18px;
  background:
    radial-gradient(420px 200px at 90% 0%, rgba(120, 180, 255, 0.18), transparent 65%),
    rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(169, 210, 255, 0.22);
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.amount .label {
  font-size: 12px;
  color: var(--ink-3);
  letter-spacing: 0.08em;
}

.amount .hint {
  font-size: 12px;
  color: var(--ink-3);
}

.methods {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  margin-top: 20px;
}

.method {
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

.method.active {
  border-color: rgba(169, 210, 255, 0.6);
  background: rgba(169, 210, 255, 0.06);
  box-shadow: 0 0 0 3px rgba(90, 150, 255, 0.1);
}

.method-icon {
  width: 34px;
  height: 34px;
  display: grid;
  place-items: center;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 700;
}

.method-icon.ali {
  background: rgba(22, 119, 255, 0.14);
  color: #7db4ff;
}

.method-icon.wx {
  background: rgba(26, 173, 25, 0.12);
  color: #7fe0a1;
}

.method-text strong {
  display: block;
  font-size: 14px;
}

.method-text small {
  color: var(--ink-3);
  font-size: 11px;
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

.qr-area {
  display: flex;
  align-items: center;
  gap: 18px;
  margin-top: 22px;
  padding: 18px;
  border: 1px dashed var(--line-strong);
  border-radius: 16px;
}

.qr {
  width: 108px;
  height: 108px;
  flex-shrink: 0;
  padding: 8px;
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 10px;
  display: grid;
  grid-template-columns: repeat(13, 1fr);
  grid-template-rows: repeat(13, 1fr);
  gap: 1px;
}

.qr span {
  background: transparent;
}

.qr span.on {
  background: #221d18;
}

.qr-tip strong {
  font-size: 14px;
}

.qr-tip p {
  margin-top: 6px;
  font-size: 12px;
  line-height: 1.7;
  color: var(--ink-3);
}

.order-line {
  display: inline-block;
  margin-top: 8px;
  font-size: 11px;
  color: var(--ink-3);
  letter-spacing: 0.04em;
}

.pay-foot {
  display: flex;
  gap: 12px;
  margin-top: 24px;
}

.pay-foot .btn {
  flex: 1;
}

.pay-fade-enter-active,
.pay-fade-leave-active {
  transition: opacity 0.2s ease;
}

.pay-fade-enter-from,
.pay-fade-leave-to {
  opacity: 0;
}

@media (max-width: 560px) {
  .methods {
    grid-template-columns: 1fr;
  }

  .qr-area {
    flex-direction: column;
    text-align: center;
  }
}
</style>
