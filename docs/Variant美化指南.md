# 用 Variant 美化「小鸟购物系统」前端 · 实操指南

> 目标：用 [variant.com](https://variant.com/community) 找设计方向 / 生成页面方案，再落到当前的 Vue 3 + Element Plus 项目里。
>
> 重要前提：Variant 生成和导出的是 **React 页面**（编辑器里有 `Export as React`，下载 `react-app.js`），
> 不是 Vue 组件。正确用法是把它当「设计稿 + 结构参考」，翻译成 Vue，而不是把 React 代码直接贴进项目。

---

## 1. Variant 是什么

- 首页输入一句想法（`See endless designs for...`），它会不断生成设计变体，向下滚动即可浏览；
- 登录后左侧有 `Compose / Chat / Community / Projects / Boards`；
- **Community** 是公开作品流，可以按关键词找电商、商品页、购物车、结算、后台等设计；
- 打开一个设计后，可以继续用对话修改（配色、布局、密度、字体），也可以复制到自己的项目；
- 编辑器里提供 **Export as React**，导出单个 `react-app.js`；转换需要时间（官方逻辑最长等待 20 分钟）。

限制：

- Community 必须登录才能看；
- 免费账号生成的设计默认是公开的（`Keep designs private` 对免费套餐不可用）；
- 导出/高级功能可能受套餐限制，以页面实际按钮为准；
- AI 设计里的商品图、文案、品牌都是假的，落到项目里要换成自己的数据。

---

## 2. 注册与熟悉界面

1. 打开 <https://variant.com/>，点 `Sign up / Sign in` 注册（邮箱或第三方登录，以页面为准）；
2. 登录后进入 `Community`，先随便点开几个设计，看看「打开后能做什么」；
3. 回到首页，在底部输入框输入一句描述，回车，观察它生成的变体；
4. 点开一个满意的设计，试着用对话让它改颜色 / 改布局 / 改成中文；
5. 找到 `Export as React` 或复制入口，确认你的套餐是否可用。

---

## 3. 给「小鸟购物系统」用的提示词

Variant 对英文提示更敏感，建议英文描述 + 中文品牌名。先给一个「种子」，再在对话里逐步细化。

### 3.1 首页

```
A refined Chinese lifestyle e-commerce storefront called "小鸟购物系统 BIRD MALL".
Warm cream paper background, ink-black text, one terracotta accent (#C4503C).
Editorial layout: slim announcement bar, centered logo and nav, search field,
category rail on the left, large hero with a product photo, 4-column product grid,
service promises footer.

Desktop 1440px, responsive, generous whitespace, 8px spacing scale,
Chinese serif headings, sans-serif body, no dark mode, no glassmorphism,
no huge video, no fake dashboard widgets.
```

### 3.2 商品列表 / 商品详情

```
A minimal product listing page for a Chinese lifestyle shop.
Left filter sidebar (category, price, sort), 3-4 column product grid,
4:5 product images, name + price + short tag, subtle hover lift.
Keep the same warm cream / terracotta palette and serif headings.
```

```
A product detail page: large 4:5 gallery on the left, sticky purchase panel on the right
(price, stock, quantity stepper, add to cart, buy now, favorite), service promises,
detail tabs below. Chinese copy, RMB prices, generous spacing, no dark mode.
```

### 3.3 购物车 / 结算

```
A cart page for a lifestyle store: selectable items with 4:5 thumbnails,
quantity steppers, subtotal, sticky order summary on the right,
free-shipping progress, empty-state illustration. Warm minimal style.
```

```
A checkout page: saved address selector, order item summary,
payment method cards (Alipay / WeChat), price breakdown, sticky "Place order" button.
Calm, trustworthy, no clutter, Chinese copy, RMB.
```

### 3.4 商家 / 管理后台

```
A clean merchant dashboard for a Chinese e-commerce platform:
left icon nav, KPI cards (orders, sales, pending shipment), revenue chart,
recent orders table, product management table with status tags.
Light warm neutral background, one accent color, dense but readable, desktop 1440px.
```

### 3.5 对话里继续细化

生成第一版后，用短句继续改，比一次写一大段更有效：

- `warmer cream background, less pure white`
- `more whitespace, larger section spacing`
- `Chinese serif headings, smaller body text`
- `4-column grid, taller product images (4:5)`
- `remove gradients and glassmorphism`
- `keep layout, switch all copy to Chinese and prices to RMB`
- `make buttons 44px tall, radius 10px`
- `add a category rail on the left`

---

## 4. 在 Community 里找参考

登录后搜索这些关键词：

`ecommerce`、`shop`、`storefront`、`product page`、`product grid`、`cart`、`checkout`、
`marketplace`、`fashion store`、`lifestyle brand`、`admin dashboard`、`orders table`

筛选时优先看：

- 信息层级清楚（标题、价格、按钮一眼能分辨）；
- 留白足够，不是把卡片塞满；
- 商品图比例统一；
- 中文排版不挤（让它在对话里改成中文再判断）；
- 颜色不超过 3 个主色。

不要直接选「最花」的；你的项目是生活好物，方向应该是**克制的编辑感**，而不是炫技。

---

## 5. 导出后怎么落到 Vue 项目

### 5.1 导出

在编辑器里点 `Export as React`，等待转换完成，会下载 `react-app.js`。
如果按钮不可用，说明当前套餐不支持；可以只用截图 + 浏览器开发者工具看布局和 CSS。

### 5.2 React → Vue 对照

| React / JSX | Vue 3 |
| --- | --- |
| `className="card"` | `class="card"` |
| `{title}` | `{{ title }}` |
| `onClick={fn}` | `@click="fn"` |
| `useState(0)` | `const count = ref(0)` |
| `useEffect(() => {}, [])` | `onMounted(() => {})` |
| `items.map(x => <div key={x.id} />)` | `<div v-for="x in items" :key="x.id" />` |
| `open && <Dialog />` | `<Dialog v-if="open" />` |
| `style={{ color: 'red' }}` | `:style="{ color: 'red' }"` |
| `<input value={x} onChange={...} />` | `<input v-model="x" />` |
| `props.title` | `defineProps<{ title: string }>()` |

示例：

```jsx
// React
<div className="product-card" onClick={() => setOpen(true)}>
  {products.map((p) => (
    <div key={p.id} className="product-card__name">{p.name}</div>
  ))}
</div>
```

```vue
<!-- Vue -->
<div class="product-card" @click="open = true">
  <div v-for="p in products" :key="p.id" class="product-card__name">
    {{ p.name }}
  </div>
</div>
```

### 5.3 样式怎么处理

- 如果导出用的是 **Tailwind 类名**：不要把几百个工具类直接搬进现有项目，建议只提取颜色、字号、间距、圆角，写进 `theme.css`；
- 如果导出用的是 **内联 style / 普通 CSS**：可以直接整理成 `<style scoped>`；
- 你的项目已经有一套设计变量（`frontend-vue/src/styles/theme.css`），优先「换 token」而不是「换整套 CSS」：

```css
:root {
  --bg: #f7f3ec;
  --surface: #fffdf9;
  --ink: #241f1b;
  --ink-2: #5b5147;
  --ink-3: #8a7d6e;
  --brand: #c4503c;
  --line: #e8ddcd;
  --radius: 16px;
}
```

---

## 6. 建议的改造顺序

不要一次全站重做，按「先 tokens、再组件、最后页面」：

1. **设计 tokens**：`frontend-vue/src/styles/theme.css`
   - 背景/卡片/文字/品牌色/边框/圆角/阴影；
   - 字号阶梯：12 / 14 / 16 / 20 / 28 / 40；
   - 间距：4 / 8 / 12 / 16 / 24 / 32 / 48。
2. **公共组件**
   - `components/layout/AppHeader.vue`、`AppFooter.vue`
   - `components/product/ProductCard.vue`
   - `components/common/EmptyState.vue`、`PagerBar.vue`
3. **核心页面**
   - `views/shop/Home.vue`
   - `views/shop/Products.vue`
   - `views/shop/ProductDetail.vue`
   - `views/shop/Cart.vue`
   - `views/shop/Checkout.vue`
   - `views/shop/Orders.vue`
4. **后台/商家**
   - 继续用 Element Plus，但套同一套 tokens；
   - 只改布局和密度，不要为了好看牺牲表格可读性。

只改 `<template>` 和 `<style>`，保留现有的 `<script setup>`、API 调用、购物车/订单逻辑。

---

## 7. 验收清单

- [ ] 1440px 桌面端首屏信息不拥挤，标题/价格/按钮层级清楚；
- [ ] 375px 手机端不横向滚动，导航可用；
- [ ] 中文长标题不溢出，按钮不被文字撑破；
- [ ] 商品图统一比例（建议 4:5），无图时有占位图；
- [ ] 颜色不超过 3 个主色，强调色只用在关键操作；
- [ ] 表格在后台可读，状态标签颜色统一；
- [ ] `npm run build` 通过，`tsc` 无报错；
- [ ] 登录、加购、结算、订单、退款流程不受影响。

---

## 8. 最省力的合作方式

你可以把以下任意一种发我，我直接帮你落到代码里：

1. Community 里看中的 2-3 个设计链接；
2. 设计页截图（首页 / 详情 / 购物车各一张）；
3. 导出的 `react-app.js`；
4. 或者只发一句你想要的方向（例如「更极简、更像 MUJI」「更年轻、更像小红书」）。

我会：

- 把 React 结构翻译成 Vue SFC；
- 复用现有 API、购物车、订单逻辑；
- 只改模板和样式，跑 `npm run build`；
- 用无头浏览器截图对比改前/改后。

---

## 9. 常见坑

- **直接把 React 代码粘进 Vue**：JSX、`className`、`useState` 都不能用；
- **引入 Tailwind 后又和现有 CSS 打架**：要么统一用 Tailwind，要么只提取 tokens；
- **照搬 AI 生成的假文案/假图片**：一定要换成自己的商品数据和品牌名；
- **只改颜色不改间距**：看起来还是会「土」，间距和字号层级比配色更关键；
- **全站一次性重做**：先改首页和商品卡，确认方向后再推广。
