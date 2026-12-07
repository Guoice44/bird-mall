<template>
  <div class="notfound">
    <div class="container inner">
      <span class="code">404</span>
      <h1>这件好物可能已经被别人带走了</h1>
      <p>页面不存在或已下架，去首页看看还在上架的商品吧。</p>
      <div class="actions">
        <router-link to="/" class="btn btn-primary">回到首页</router-link>
        <router-link to="/products" class="btn btn-outline">逛全部商品</router-link>
      </div>
      <div class="deco" aria-hidden="true">
        <span v-for="i in 9" :key="i" :style="{ '--i': i }" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
/** 404 页 */
</script>

<style scoped>
.notfound {
  min-height: 100vh;
  display: grid;
  place-items: center;
  background:
    radial-gradient(700px 500px at 20% 10%, #fff8ee 0%, rgba(255, 248, 238, 0) 60%),
    var(--bg);
}

.inner {
  position: relative;
  text-align: center;
  padding: 64px 24px;
}

.code {
  font-family: var(--font-display);
  font-size: clamp(72px, 12vw, 150px);
  line-height: 1;
  color: var(--brand);
  letter-spacing: 0.1em;
}

h1 {
  margin-top: 12px;
  font-family: var(--font-display);
  font-size: clamp(20px, 2.4vw, 30px);
}

p {
  margin-top: 14px;
  color: var(--ink-3);
  font-size: 13px;
}

.actions {
  display: flex;
  justify-content: center;
  gap: 12px;
  margin-top: 30px;
}

.deco {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.deco span {
  position: absolute;
  width: calc(6px + var(--i) * 2px);
  height: calc(6px + var(--i) * 2px);
  border-radius: 50%;
  border: 1px solid var(--line-strong);
  opacity: 0.5;
  left: calc(8% + var(--i) * 9%);
  top: calc(12% + var(--i) * 7%);
}
</style>
