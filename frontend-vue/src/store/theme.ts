import { ref, watch } from 'vue'

/**
 * 全局明暗主题。
 *
 * - 认证页、商城、后台共用同一个状态；
 * - 写入 localStorage，刷新/跳转后保持；
 * - 同步 html[data-theme] 与 Element Plus 的 dark class。
 */
export type Theme = 'dark' | 'light'

const STORAGE_KEY = 'bird_theme'
const LEGACY_AUTH_KEY = 'bird_auth_theme'
const LEGACY_AUTH_KEY_OLD = 'shiguang_auth_theme'

function initialTheme(): Theme {
  const saved =
    localStorage.getItem(STORAGE_KEY) ||
    localStorage.getItem(LEGACY_AUTH_KEY) ||
    localStorage.getItem(LEGACY_AUTH_KEY_OLD)
  return saved === 'light' ? 'light' : 'dark'
}

export const theme = ref<Theme>(initialTheme())

function applyTheme(value: Theme) {
  const root = document.documentElement
  root.dataset.theme = value
  root.classList.toggle('dark', value === 'dark')
  root.style.colorScheme = value
  localStorage.setItem(STORAGE_KEY, value)

  const meta = document.querySelector('meta[name="theme-color"]')
  if (meta) {
    meta.setAttribute('content', value === 'light' ? '#f4f7fb' : '#05070b')
  }
}

watch(theme, applyTheme, { immediate: true })

export function toggleTheme() {
  theme.value = theme.value === 'dark' ? 'light' : 'dark'
}

export function setTheme(value: Theme) {
  theme.value = value
}
