<template>
  <div class="app-shell">
    <div v-if="showAurora" class="global-aurora" aria-hidden="true">
      <AuroraCanvas :theme="theme" />
    </div>
    <div v-if="showAurora" class="global-veil" aria-hidden="true" />
    <div class="app-content">
      <router-view />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import AuroraCanvas from './components/auth/AuroraCanvas.vue'
import { theme } from './store/theme'

/**
 * 应用外壳。
 * - 除认证页外，全站共用一层固定的动态极光背景，保证主站与登录页视觉一致；
 * - 认证页自己有完整强度的 shader，所以这里用 route.meta.auth 排除，避免叠两层。
 */
const route = useRoute()
const showAurora = computed(() => !route.meta.auth)
</script>

<style scoped>
.app-shell {
  position: relative;
  min-height: 100vh;
  isolation: isolate;
}

.global-aurora {
  position: fixed;
  inset: 0;
  z-index: 0;
  opacity: 0.55;
  pointer-events: none;
}

.global-aurora :deep(canvas) {
  position: absolute;
  inset: 0;
}

.global-veil {
  position: fixed;
  inset: 0;
  z-index: 0;
  pointer-events: none;
  background:
    linear-gradient(180deg, rgba(5, 7, 11, 0.12) 0%, rgba(5, 7, 11, 0.72) 58%, #05070b 100%),
    radial-gradient(900px 500px at 20% 0%, rgba(5, 7, 11, 0.1), rgba(5, 7, 11, 0.55));
}

.app-content {
  position: relative;
  z-index: 1;
  min-height: 100vh;
}
</style>
