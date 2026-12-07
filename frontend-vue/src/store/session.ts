import { computed, ref } from 'vue'
import type { User } from '../types'

/**
 * 会话状态（轻量级全局 store，无需引入 Pinia）。
 *
 * 统一管理 token / 用户信息 / 购物车角标，避免各页面各自读写 localStorage 导致状态不同步。
 */

const TOKEN_KEY = 'token'
const USER_KEY = 'bird_user'
const LEGACY_USER_KEY = 'shiguang_user'

const token = ref<string>(localStorage.getItem(TOKEN_KEY) || '')
const user = ref<User | null>(readUser())

function readUser(): User | null {
  const raw = localStorage.getItem(USER_KEY) || localStorage.getItem(LEGACY_USER_KEY)
  if (!raw) {
    return null
  }
  try {
    const parsed = JSON.parse(raw) as User
    // 兼容旧 key，避免升级后已登录用户被强制退出
    if (!localStorage.getItem(USER_KEY)) {
      localStorage.setItem(USER_KEY, raw)
    }
    return parsed
  } catch {
    return null
  }
}

/** 路由守卫等非组件场景读取当前用户 */
export function getStoredUser(): User | null {
  return readUser()
}

export function saveSession(newToken: string, newUser: User) {
  token.value = newToken
  user.value = newUser
  localStorage.setItem(TOKEN_KEY, newToken)
  localStorage.setItem(USER_KEY, JSON.stringify(newUser))
}

export function updateUser(newUser: User) {
  user.value = newUser
  localStorage.setItem(USER_KEY, JSON.stringify(newUser))
}

export function clearSession() {
  token.value = ''
  user.value = null
  cartCount.value = 0
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
  localStorage.removeItem(LEGACY_USER_KEY)
}

export function getToken(): string {
  return token.value
}

const isLoggedIn = computed(() => Boolean(token.value))
const role = computed(() => user.value?.role || '')
const displayName = computed(() => user.value?.username || '同学')
const avatar = computed(() => user.value?.avatar || '')
const isConsumer = computed(() => role.value === 'consumer')

/** 购物车角标数量 */
const cartCount = ref(0)

export function useSession() {
  return { token, user, isLoggedIn, role, displayName, avatar, isConsumer, cartCount }
}

export { token, user, isLoggedIn, role, displayName, avatar, isConsumer, cartCount }
