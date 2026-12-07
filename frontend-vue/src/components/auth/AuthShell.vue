<template>
  <div class="auth-shell" :data-theme="theme">
    <AuroraCanvas :theme="theme" />
    <div class="fallback-glow" aria-hidden="true" />
    <div class="grid-overlay" aria-hidden="true" />
    <div class="grain" aria-hidden="true" />

    <header class="auth-top">
      <router-link to="/" class="auth-brand">
        <span class="brand-mark">鸟</span>
        <span class="brand-text">小鸟购物系统<span>.CORE</span></span>
      </router-link>

      <div class="top-meta">
        <span class="version mono">V03.01</span>
        <button class="theme-toggle mono" type="button" :aria-label="theme === 'dark' ? '切换到浅色' : '切换到深色'" @click="toggleTheme">
          <svg v-if="theme === 'dark'" viewBox="0 0 24 24" width="12" height="12" fill="none" stroke="currentColor" stroke-width="1.8">
            <path d="M21 12.8A9 9 0 1 1 11.2 3a7 7 0 0 0 9.8 9.8Z" />
          </svg>
          <svg v-else viewBox="0 0 24 24" width="12" height="12" fill="none" stroke="currentColor" stroke-width="1.8">
            <circle cx="12" cy="12" r="4" />
            <path d="M12 2v2M12 20v2M2 12h2M20 12h2M4.9 4.9l1.4 1.4M17.7 17.7l1.4 1.4M19.1 4.9l-1.4 1.4M6.3 17.7l-1.4 1.4" />
          </svg>
          <span>{{ theme === 'dark' ? 'DARK' : 'LIGHT' }}</span>
        </button>
        <span class="online mono"><i />ONLINE</span>
      </div>
    </header>

    <div class="side-copy mono" aria-hidden="true">
      <span>SECURE</span>
      <span>SESSION</span>
      <span>2026</span>
    </div>

    <main class="auth-stage">
      <div class="stage-spacer" aria-hidden="true" />
      <section class="auth-card">
        <span class="auth-chip mono">{{ eyebrow }}</span>
        <h1>{{ title }}</h1>
        <p class="auth-subtitle">{{ subtitle }}</p>
        <slot />
      </section>
    </main>

    <footer class="auth-foot mono">
      <span>UPLINK_ESTABLISHED_</span>
      <span>BIRD MALL © 2026</span>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { toggleTheme, theme } from '../../store/theme'
import AuroraCanvas from './AuroraCanvas.vue'

/**
 * 登录 / 注册 / 找回密码共用的动态认证外壳。
 *
 * 视觉参考：Variant 社区「AURA.IDENTITY / Authenticate」设计。
 * 背景不是静态图片，而是 WebGL 实时着色器（见 AuroraCanvas），
 * 会随时间流动、跟随鼠标产生轻微视差，并支持深色 / 浅色切换。
 */
defineProps<{
  eyebrow: string
  title: string
  subtitle: string
}>()
</script>

<style scoped>
.auth-shell,
.auth-shell * {
  box-sizing: border-box;
}

.auth-shell {
  --ease: cubic-bezier(0.16, 1, 0.3, 1);
  --bg: #030407;
  --text: #ffffff;
  --muted: rgba(255, 255, 255, 0.5);
  --tech: rgba(255, 255, 255, 0.3);
  --surface-1: rgba(255, 255, 255, 0.02);
  --surface-2: rgba(255, 255, 255, 0.05);
  --surface-3: rgba(255, 255, 255, 0.1);
  --border: rgba(255, 255, 255, 0.12);
  --border-soft: rgba(255, 255, 255, 0.08);
  --card-top: rgba(255, 255, 255, 0.075);
  --card-bottom: rgba(255, 255, 255, 0.03);
  --card-base: rgba(8, 12, 20, 0.55);
  --accent: #ffffff;
  --accent-hover: #e0edff;
  --accent-text: #05070b;
  --glow: 255, 255, 255;
  --chip-text: rgba(255, 255, 255, 0.72);
  --placeholder: rgba(255, 255, 255, 0.26);
  --label: rgba(255, 255, 255, 0.42);
  --link: rgba(255, 255, 255, 0.78);
  --dot: rgba(180, 220, 255, 0.75);
  --focus-border: rgba(160, 205, 255, 0.55);
  --focus-ring: rgba(90, 150, 255, 0.12);
  --error-bg: rgba(255, 70, 70, 0.08);
  --error-border: rgba(255, 100, 100, 0.22);
  --error-text: #ffb4b4;

  position: relative;
  min-height: 100vh;
  overflow-x: hidden;
  overflow-y: auto;
  background: var(--bg);
  color: var(--text);
  font-family: 'Space Grotesk', 'Inter', 'Segoe UI', 'PingFang SC', 'Microsoft YaHei', sans-serif;
  isolation: isolate;
  transition:
    background-color 0.6s var(--ease),
    color 0.6s var(--ease);
}

.auth-shell[data-theme='light'] {
  --bg: #f5f7fa;
  --text: #050608;
  --muted: rgba(0, 0, 0, 0.5);
  --tech: rgba(0, 0, 0, 0.3);
  --surface-1: rgba(0, 0, 0, 0.03);
  --surface-2: rgba(0, 0, 0, 0.06);
  --surface-3: rgba(0, 0, 0, 0.1);
  --border: rgba(0, 0, 0, 0.1);
  --border-soft: rgba(0, 0, 0, 0.07);
  --card-top: rgba(255, 255, 255, 0.86);
  --card-bottom: rgba(255, 255, 255, 0.55);
  --card-base: rgba(255, 255, 255, 0.55);
  --accent: #050608;
  --accent-hover: #1a1e26;
  --accent-text: #ffffff;
  --glow: 0, 0, 0;
  --chip-text: rgba(0, 0, 0, 0.7);
  --placeholder: rgba(0, 0, 0, 0.3);
  --label: rgba(0, 0, 0, 0.45);
  --link: rgba(0, 0, 0, 0.75);
  --dot: rgba(60, 90, 140, 0.6);
  --focus-border: rgba(40, 90, 180, 0.45);
  --focus-ring: rgba(60, 110, 200, 0.1);
  --error-bg: rgba(200, 30, 30, 0.06);
  --error-border: rgba(180, 30, 30, 0.18);
  --error-text: #a51f1f;
}

/* WebGL 不可用时的兜底光晕 */
.fallback-glow {
  position: absolute;
  inset: 0;
  z-index: 0;
  pointer-events: none;
  background:
    radial-gradient(closest-side at 62% 38%, rgba(180, 220, 255, 0.28), transparent 68%),
    radial-gradient(closest-side at 48% 62%, rgba(50, 110, 255, 0.18), transparent 72%);
  filter: blur(30px);
  opacity: 0.9;
}

.grid-overlay {
  position: absolute;
  inset: 0;
  z-index: 1;
  background-image:
    linear-gradient(rgba(255, 255, 255, 0.035) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.035) 1px, transparent 1px);
  background-size: 72px 72px;
  opacity: 0.5;
  -webkit-mask-image: radial-gradient(ellipse at 58% 42%, #000 18%, transparent 74%);
  mask-image: radial-gradient(ellipse at 58% 42%, #000 18%, transparent 74%);
}

.auth-shell[data-theme='light'] .grid-overlay {
  background-image:
    linear-gradient(rgba(0, 0, 0, 0.04) 1px, transparent 1px),
    linear-gradient(90deg, rgba(0, 0, 0, 0.04) 1px, transparent 1px);
  opacity: 0.45;
}

.grain {
  position: absolute;
  inset: 0;
  z-index: 2;
  opacity: 0.14;
  mix-blend-mode: overlay;
  pointer-events: none;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='180' height='180'%3E%3Cfilter id='n'%3E%3CfeTurbulence type='fractalNoise' baseFrequency='0.9' numOctaves='2' stitchTiles='stitch'/%3E%3C/filter%3E%3Crect width='180' height='180' filter='url(%23n)' opacity='0.45'/%3E%3C/svg%3E");
}

/* ---------- 顶栏 ---------- */
.auth-top {
  position: absolute;
  top: 28px;
  left: 44px;
  right: 44px;
  z-index: 5;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
}

.auth-brand {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  color: var(--text);
  opacity: 0.82;
  transition: opacity 0.2s ease;
}

.auth-brand:hover {
  opacity: 1;
}

.brand-mark {
  width: 26px;
  height: 26px;
  display: grid;
  place-items: center;
  border: 1px solid var(--border);
  border-radius: 8px;
  font-family: 'Songti SC', 'Noto Serif SC', serif;
  font-size: 14px;
  color: var(--text);
  background: var(--surface-1);
}

.brand-text {
  font-family: 'JetBrains Mono', 'SFMono-Regular', Consolas, monospace;
  font-size: 11px;
  letter-spacing: 0.18em;
}

.brand-text span {
  color: var(--tech);
}

.top-meta {
  display: flex;
  align-items: center;
  gap: 14px;
  font-size: 10px;
  letter-spacing: 0.18em;
  color: var(--tech);
}

.version {
  font-size: 10px;
}

.theme-toggle {
  height: 34px;
  padding: 0 13px;
  display: inline-flex;
  align-items: center;
  gap: 7px;
  border: 1px solid var(--border-soft);
  border-radius: 999px;
  background: var(--surface-1);
  color: var(--text);
  font-size: 9px;
  letter-spacing: 0.14em;
  cursor: pointer;
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  transition:
    background-color 0.25s ease,
    border-color 0.25s ease,
    transform 0.25s ease;
}

.theme-toggle:hover {
  background: var(--surface-2);
  border-color: var(--border);
}

.theme-toggle:active {
  transform: scale(0.97);
}

.online {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  color: var(--muted);
}

.online i {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--text);
  box-shadow: 0 0 10px rgba(var(--glow), 0.8);
  animation: pulse 2.4s ease-in-out infinite;
}

@keyframes pulse {
  0%,
  100% {
    opacity: 0.55;
    transform: scale(0.9);
  }
  50% {
    opacity: 1;
    transform: scale(1);
  }
}

/* ---------- 右侧竖排文字 ---------- */
.side-copy {
  position: absolute;
  right: 22px;
  top: 50%;
  z-index: 4;
  transform: translateY(-50%);
  writing-mode: vertical-rl;
  display: flex;
  gap: 22px;
  font-size: 9px;
  letter-spacing: 0.3em;
  color: var(--tech);
}

/* ---------- 舞台与卡片 ---------- */
.auth-stage {
  position: relative;
  z-index: 3;
  min-height: 100vh;
  display: grid;
  grid-template-columns: 1fr minmax(380px, 452px);
  align-items: center;
  gap: 40px;
  padding: 110px 9vw 90px 7vw;
}

.auth-card {
  position: relative;
  padding: 34px 34px 30px;
  border-radius: 40px;
  border: 1px solid var(--border);
  background:
    linear-gradient(180deg, var(--card-top), var(--card-bottom)),
    var(--card-base);
  backdrop-filter: blur(26px) saturate(140%);
  -webkit-backdrop-filter: blur(26px) saturate(140%);
  box-shadow:
    0 30px 90px rgba(0, 0, 0, 0.45),
    inset 0 1px 0 rgba(255, 255, 255, 0.12);
  animation: card-in 0.9s var(--ease) both;
}

.auth-shell[data-theme='light'] .auth-card {
  box-shadow:
    0 30px 80px rgba(20, 32, 54, 0.12),
    inset 0 1px 0 rgba(255, 255, 255, 0.9);
}

@keyframes card-in {
  from {
    transform: translateY(22px) scale(0.99);
  }
  to {
    transform: translateY(0) scale(1);
  }
}

.auth-chip {
  display: inline-flex;
  align-items: center;
  height: 24px;
  padding: 0 10px;
  border-radius: 999px;
  background: var(--surface-2);
  border: 1px solid var(--border-soft);
  font-size: 9px;
  letter-spacing: 0.2em;
  color: var(--chip-text);
}

.auth-card h1 {
  margin: 18px 0 10px;
  font-size: 46px;
  line-height: 1.02;
  letter-spacing: -0.045em;
  font-weight: 500;
  color: var(--text);
}

.auth-subtitle {
  margin: 0;
  font-size: 13px;
  line-height: 1.75;
  color: var(--muted);
}

.mono {
  font-family: 'JetBrains Mono', 'SFMono-Regular', Consolas, monospace;
}

/* ---------- 表单（插槽内容） ---------- */
:deep(.auth-field) {
  display: block;
  margin-top: 20px;
}

:deep(.auth-label) {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
  font-family: 'JetBrains Mono', 'SFMono-Regular', Consolas, monospace;
  font-size: 9px;
  letter-spacing: 0.18em;
  color: var(--label);
}

:deep(.auth-label a) {
  color: var(--link);
  letter-spacing: 0.08em;
}

:deep(.auth-label a:hover) {
  color: var(--text);
}

:deep(.auth-input) {
  width: 100%;
  height: 52px;
  padding: 0 18px;
  border-radius: 999px;
  border: 1px solid var(--border-soft);
  background: var(--surface-2);
  color: var(--text);
  font-size: 14px;
  outline: none;
  transition:
    border-color 0.25s ease,
    background-color 0.25s ease,
    box-shadow 0.25s ease;
}

:deep(.auth-input::placeholder) {
  color: var(--placeholder);
}

:deep(.auth-input:focus) {
  border-color: var(--focus-border);
  background: var(--surface-3);
  box-shadow: 0 0 0 4px var(--focus-ring);
}

:deep(.auth-input:-webkit-autofill) {
  -webkit-text-fill-color: var(--text);
  -webkit-box-shadow: 0 0 0 1000px var(--bg) inset;
  transition: background-color 9999s ease-out;
}

:deep(.auth-submit) {
  width: 100%;
  height: 58px;
  margin-top: 26px;
  padding: 0 22px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  border: 0;
  border-radius: 999px;
  background: var(--accent);
  color: var(--accent-text);
  font-size: 13px;
  font-weight: 650;
  letter-spacing: 0.12em;
  cursor: pointer;
  box-shadow: 0 0 40px rgba(var(--glow), 0.2);
  transition:
    transform 0.25s var(--ease),
    box-shadow 0.25s ease,
    background-color 0.25s ease,
    opacity 0.25s ease;
}

:deep(.auth-submit:hover:not(:disabled)) {
  background: var(--accent-hover);
  transform: translateY(-2px);
  box-shadow: 0 0 60px rgba(var(--glow), 0.3);
}

:deep(.auth-submit:disabled) {
  opacity: 0.55;
  cursor: not-allowed;
}

:deep(.auth-submit .arrow) {
  font-size: 19px;
  line-height: 1;
  transition: transform 0.25s var(--ease);
}

:deep(.auth-submit:hover:not(:disabled) .arrow) {
  transform: translateX(4px);
}

:deep(.auth-error) {
  margin: 16px 0 0;
  padding: 10px 12px;
  border-radius: 14px;
  border: 1px solid var(--error-border);
  background: var(--error-bg);
  color: var(--error-text);
  font-size: 12px;
  line-height: 1.6;
}

:deep(.auth-trust) {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
  margin-top: 20px;
}

:deep(.trust-pill) {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  height: 32px;
  border-radius: 999px;
  border: 1px solid var(--border-soft);
  background: var(--surface-1);
  font-family: 'JetBrains Mono', 'SFMono-Regular', Consolas, monospace;
  font-size: 8px;
  letter-spacing: 0.14em;
  color: var(--tech);
  white-space: nowrap;
}

:deep(.trust-pill i) {
  width: 4px;
  height: 4px;
  border-radius: 50%;
  background: var(--dot);
}

:deep(.auth-links) {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: 22px;
  padding-top: 18px;
  border-top: 1px solid var(--border-soft);
  font-family: 'JetBrains Mono', 'SFMono-Regular', Consolas, monospace;
  font-size: 9px;
  letter-spacing: 0.12em;
  color: var(--tech);
}

:deep(.auth-links a) {
  color: var(--link);
}

:deep(.auth-links a:hover) {
  color: var(--text);
  text-decoration: underline;
  text-underline-offset: 3px;
}

/* ---------- 底部 ---------- */
.auth-foot {
  position: absolute;
  left: 44px;
  right: 44px;
  bottom: 26px;
  z-index: 5;
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 9px;
  letter-spacing: 0.22em;
  color: var(--tech);
}

/* ---------- 响应式 ---------- */
@media (max-width: 900px) {
  .auth-stage {
    grid-template-columns: minmax(0, 1fr);
    padding: 104px 20px 92px;
  }

  .stage-spacer,
  .side-copy {
    display: none;
  }

  .auth-card {
    width: 100%;
    max-width: 480px;
    margin: 0 auto;
    padding: 28px 22px 24px;
    border-radius: 30px;
  }

  .auth-card h1 {
    font-size: 36px;
  }

  .auth-top,
  .auth-foot {
    left: 20px;
    right: 20px;
  }

  .auth-top {
    top: 22px;
  }

  .version {
    display: none;
  }

  .top-meta {
    gap: 10px;
  }

  .online {
    display: none;
  }
}

@media (prefers-reduced-motion: reduce) {
  .auth-card {
    animation: none;
  }

  .online i {
    animation: none;
  }
}
</style>
