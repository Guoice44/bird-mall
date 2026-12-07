<template>
  <footer class="site-footer" id="service">
    <div class="container footer-top">
      <div class="promise">
        <div v-for="(item, index) in promises" :key="item.title" class="promise-item">
          <span class="promise-index">0{{ index + 1 }}</span>
          <div>
            <strong>{{ item.title }}</strong>
            <p>{{ item.desc }}</p>
          </div>
        </div>
      </div>

      <div class="footer-grid">
        <div class="footer-brand">
          <div class="brand-row">
            <span class="brand-mark">鸟</span>
            <strong>小鸟购物系统</strong>
          </div>
          <p>把值得久用的好物，挑进日常。选品团队每周上新，只留下经得起时间的物件。</p>
          <div class="meta">BIRD MALL · 毕业设计作品</div>
        </div>
        <div class="footer-links">
          <h4>逛一逛</h4>
          <router-link to="/products">全部商品</router-link>
          <router-link to="/products?sort=priceAsc">价格从低到高</router-link>
          <router-link to="/favorites">我的收藏</router-link>
        </div>
        <div class="footer-links">
          <h4>服务</h4>
          <a href="#service">七天无理由退换</a>
          <a href="#service">订单与售后</a>
          <a href="#service">商家入驻</a>
        </div>
        <div class="footer-links">
          <h4>账户</h4>
          <router-link to="/login">登录</router-link>
          <router-link to="/register">注册</router-link>
          <router-link to="/profile">个人中心</router-link>
        </div>
      </div>
    </div>

    <div class="footer-bottom">
      <div class="container bottom-inner">
        <span>© 2026 小鸟购物系统 BIRD MALL</span>
        <span class="sep">·</span>
        <span>Spring Boot 3 + Vue 3 + MyBatis-Plus</span>
        <span class="spacer" />
        <span>本平台为教学演示环境，支付为模拟流程</span>
      </div>
    </div>
  </footer>
</template>

<script setup lang="ts">
/** 商城页脚：服务承诺 + 导航 + 版权信息 */
const promises = [
  { title: '正品保障', desc: '平台直采，假一赔十' },
  { title: '48h 发货', desc: '下单后极速出库' },
  { title: '七天无理由', desc: '不满意随时退换' },
  { title: '专属客服', desc: '9:00 - 21:00 在线' },
]
</script>

<style scoped>
.site-footer {
  margin-top: 88px;
  background: rgba(5, 7, 11, 0.55);
  border-top: 1px solid var(--line);
  backdrop-filter: blur(18px);
}

.footer-top {
  padding: 46px 24px 34px;
}

.promise {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  padding-bottom: 34px;
  border-bottom: 1px solid var(--line);
}

.promise-item {
  display: flex;
  align-items: flex-start;
  gap: 14px;
}

.promise-index {
  font-family: var(--font-mono);
  font-size: 9px;
  letter-spacing: 0.16em;
  color: var(--ink-3);
  padding-top: 4px;
}

.promise-item strong {
  display: block;
  font-size: 13px;
  font-weight: 500;
  letter-spacing: 0.04em;
}

.promise-item p {
  margin-top: 5px;
  font-size: 11px;
  line-height: 1.7;
  color: var(--ink-3);
}

.footer-grid {
  display: grid;
  grid-template-columns: 2fr repeat(3, 1fr);
  gap: 32px;
  padding-top: 34px;
}

.footer-brand .brand-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.footer-brand .brand-mark {
  width: 34px;
  height: 34px;
  display: grid;
  place-items: center;
  border-radius: 9px;
  border: 1px solid var(--line-strong);
  background: rgba(255, 255, 255, 0.04);
  color: #fff;
  font-family: 'Songti SC', 'Noto Serif SC', serif;
  font-size: 17px;
}

.footer-brand .brand-row strong {
  font-size: 17px;
  font-weight: 500;
  letter-spacing: 0.12em;
}

.footer-brand p {
  margin-top: 14px;
  max-width: 360px;
  font-size: 12px;
  line-height: 1.9;
  color: var(--ink-2);
}

.footer-brand .meta {
  margin-top: 16px;
  font-family: var(--font-mono);
  font-size: 9px;
  letter-spacing: 0.18em;
  color: var(--ink-3);
}

.footer-links {
  display: flex;
  flex-direction: column;
  gap: 12px;
  font-size: 12px;
  color: var(--ink-2);
}

.footer-links h4 {
  margin-bottom: 4px;
  font-family: var(--font-mono);
  font-size: 9px;
  font-weight: 400;
  color: var(--ink-3);
  letter-spacing: 0.18em;
  text-transform: uppercase;
}

.footer-links a:hover {
  color: var(--ink);
}

.footer-bottom {
  border-top: 1px solid var(--line);
  font-family: var(--font-mono);
  font-size: 9px;
  letter-spacing: 0.08em;
  color: var(--ink-3);
}

.bottom-inner {
  display: flex;
  align-items: center;
  gap: 8px;
  height: 52px;
}

.bottom-inner .sep {
  opacity: 0.4;
}

.spacer {
  flex: 1;
}

@media (max-width: 900px) {
  .promise {
    grid-template-columns: repeat(2, 1fr);
  }

  .footer-grid {
    grid-template-columns: 1fr 1fr;
  }
}

@media (max-width: 600px) {
  .promise {
    grid-template-columns: 1fr;
  }

  .footer-grid {
    grid-template-columns: 1fr;
  }

  .bottom-inner {
    flex-wrap: wrap;
    height: auto;
    padding: 16px 24px;
  }

  .spacer {
    display: none;
  }
}
</style>
