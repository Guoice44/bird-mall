/** 金额、日期、状态等展示格式化工具 */

export function money(value: number | string | null | undefined): string {
  const num = Number(value ?? 0)
  return num.toFixed(2)
}

/** 只格式化整数部分（列表页常见写法：¥1,299） */
export function moneyInt(value: number | string | null | undefined): string {
  const num = Number(value ?? 0)
  return num.toLocaleString('zh-CN', { maximumFractionDigits: 0 })
}

export function formatDate(value: string | Date | null | undefined, withTime = true): string {
  if (!value) {
    return ''
  }
  const date = typeof value === 'string' ? new Date(value.replace(' ', 'T')) : value
  if (Number.isNaN(date.getTime())) {
    return String(value)
  }
  const pad = (n: number) => String(n).padStart(2, '0')
  const base = `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
  return withTime ? `${base} ${pad(date.getHours())}:${pad(date.getMinutes())}` : base
}

export const ORDER_STATUS_TEXT: Record<number, string> = {
  0: '待支付',
  1: '待发货',
  2: '待收货',
  3: '已完成',
  4: '已取消',
}

export const ORDER_STATUS_CLASS: Record<number, string> = {
  0: 'status-pay',
  1: 'status-ship',
  2: 'status-receive',
  3: 'status-done',
  4: 'status-cancel',
}

export function orderStatusText(status: number | null | undefined): string {
  return ORDER_STATUS_TEXT[status ?? -1] || '未知状态'
}

export const REFUND_STATUS_TEXT: Record<number, string> = {
  0: '退款审核中',
  1: '退款成功',
  2: '退款被驳回',
}

export const PAY_TYPE_TEXT: Record<string, string> = {
  alipay: '支付宝',
  wechat: '微信支付',
}

/** 图片缺失时的占位渐变，避免页面出现破图 */
export function fallbackImage(name: string, seed: number): string {
  const palettes = [
    ['#f6e3d5', '#e7b99a'],
    ['#e6ece4', '#b7c7b2'],
    ['#ece7e1', '#cfc3b7'],
    ['#e3e8ef', '#b3c2d3'],
    ['#f3e5e2', '#d9b0a9'],
  ]
  const pair = palettes[Math.abs(seed) % palettes.length]
  const text = (name || '小鸟购物系统').slice(0, 6)
  const svg = `<svg xmlns="http://www.w3.org/2000/svg" width="600" height="600">
    <defs><linearGradient id="g" x1="0" y1="0" x2="1" y2="1">
      <stop offset="0" stop-color="${pair[0]}"/><stop offset="1" stop-color="${pair[1]}"/>
    </linearGradient></defs>
    <rect width="600" height="600" fill="url(#g)"/>
    <circle cx="470" cy="140" r="90" fill="rgba(255,255,255,0.35)"/>
    <circle cx="120" cy="480" r="140" fill="rgba(255,255,255,0.22)"/>
    <text x="300" y="320" font-size="56" font-family="serif" fill="#2b2622" text-anchor="middle">${text}</text>
  </svg>`
  return `data:image/svg+xml;charset=utf-8,${encodeURIComponent(svg)}`
}

export function resolveImage(url: string | null | undefined, name: string, seed: number): string {
  if (!url) {
    return fallbackImage(name, seed)
  }
  // 历史数据里存在已失效/被浏览器拦截的外链域名，直接使用本地占位图，避免控制台报错
  const brokenHosts = [
    'bpic.588ku.com',
    'trae-api-cn.mchost.guru',
    'img.tukuppt.com',
    'img95.699pic.com',
    'preview.qiantucdn.com',
    'pic.mksucai.com',
  ]
  if (brokenHosts.some((host) => url.includes(host))) {
    return fallbackImage(name, seed)
  }
  if (url.startsWith('http://localhost:8080')) {
    // 后端历史数据里写死了 localhost:8080，这里做一次兼容替换
    return url.replace('http://localhost:8080', '')
  }
  return url
}

/**
 * 图片加载失败时替换为占位图。
 * 商品图多由商家填写外链，外链失效时避免出现破图或 alt 文本。
 */
export function setImageFallback(event: Event, name: string, seed: number): void {
  const target = event.target as HTMLImageElement | null
  if (!target || target.dataset.fallbackApplied === '1') {
    return
  }
  target.dataset.fallbackApplied = '1'
  target.src = fallbackImage(name, seed)
}
