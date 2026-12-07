<template>
  <header class="console-bar">
    <router-link to="/" class="console-brand">
      <span class="mark">鸟</span>
      <span class="copy">
        <strong>小鸟购物系统</strong>
        <small>{{ subtitle }}</small>
      </span>
    </router-link>

    <div class="console-actions">
      <button class="console-btn theme-btn" type="button" @click="toggleTheme">
        <svg v-if="theme === 'dark'" viewBox="0 0 24 24" width="12" height="12" fill="none" stroke="currentColor" stroke-width="1.8">
          <path d="M21 12.8A9 9 0 1 1 11.2 3a7 7 0 0 0 9.8 9.8Z" />
        </svg>
        <svg v-else viewBox="0 0 24 24" width="12" height="12" fill="none" stroke="currentColor" stroke-width="1.8">
          <circle cx="12" cy="12" r="4" />
          <path d="M12 2v2M12 20v2M2 12h2M20 12h2M4.9 4.9l1.4 1.4M17.7 17.7l1.4 1.4M19.1 4.9l-1.4 1.4M6.3 17.7l-1.4 1.4" />
        </svg>
        <span>{{ theme === 'dark' ? 'DARK' : 'LIGHT' }}</span>
      </button>
      <router-link to="/" class="console-btn">返回商城</router-link>
      <button class="console-btn danger" type="button" @click="logout">退出</button>
    </div>
  </header>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { authApi } from '../../api/shop'
import { clearSession } from '../../store/session'
import { theme, toggleTheme } from '../../store/theme'

/**
 * 后台控制台顶部栏：
 * 统一品牌、主题切换、返回商城与退出入口，让商家/平台后台和主站使用同一套设计语言。
 */
defineProps<{ subtitle: string }>()

const router = useRouter()

async function logout() {
  try {
    await ElMessageBox.confirm('确认退出当前账号吗？', '退出登录', {
      confirmButtonText: '退出',
      cancelButtonText: '再想想',
      type: 'warning',
    })
  } catch {
    return
  }
  try {
    await authApi.logout()
  } catch {
    /* 无状态 JWT：服务端失败也允许本地退出 */
  }
  clearSession()
  router.push('/login')
}
</script>

<style scoped>
.console-bar {
  position: relative;
  z-index: 5;
  width: min(1200px, calc(100% - 40px));
  margin: 22px auto 0;
  padding: 10px 14px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  border: 1px solid var(--line);
  border-radius: 16px;
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.06), rgba(255, 255, 255, 0.02)),
    rgba(8, 12, 20, 0.62);
  backdrop-filter: blur(20px) saturate(130%);
  box-shadow: var(--shadow-sm);
}

.console-brand {
  display: flex;
  align-items: center;
  gap: 10px;
  color: var(--ink);
  min-width: 0;
}

.mark {
  width: 34px;
  height: 34px;
  display: grid;
  place-items: center;
  flex-shrink: 0;
  border-radius: 9px;
  border: 1px solid var(--line-strong);
  background: rgba(255, 255, 255, 0.04);
  font-family: 'Songti SC', 'Noto Serif SC', serif;
  font-size: 17px;
  color: var(--ink);
}

.copy {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.copy strong {
  font-size: 14px;
  font-weight: 500;
  letter-spacing: 0.1em;
  white-space: nowrap;
}

.copy small {
  font-family: var(--font-mono);
  font-size: 8px;
  letter-spacing: 0.16em;
  color: var(--ink-3);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.console-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
}

.console-btn {
  height: 32px;
  padding: 0 12px;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  border: 1px solid var(--line);
  border-radius: 999px;
  background: transparent;
  color: var(--ink-2);
  font-family: var(--font-mono);
  font-size: 9px;
  letter-spacing: 0.1em;
  cursor: pointer;
  transition: background 0.2s ease, border-color 0.2s ease, color 0.2s ease;
}

.console-btn:hover {
  background: rgba(255, 255, 255, 0.06);
  border-color: var(--line-strong);
  color: var(--ink);
}

.console-btn.danger {
  color: rgba(255, 180, 180, 0.8);
}

.console-btn.danger:hover {
  background: rgba(255, 80, 80, 0.08);
  border-color: rgba(255, 100, 100, 0.24);
  color: #ffb4b4;
}

@media (max-width: 720px) {
  .console-bar {
    width: calc(100% - 24px);
    margin-top: 12px;
    padding: 8px 10px;
    gap: 8px;
    border-radius: 14px;
  }

  .copy small {
    display: none;
  }

  .copy strong {
    font-size: 13px;
  }

  .console-actions {
    gap: 4px;
  }

  .console-btn {
    height: 28px;
    padding: 0 8px;
    font-size: 8px;
  }
}
</style>
