<template>
  <AuthShell
    eyebrow="AURA.IDENTITY"
    title="Authenticate"
    subtitle="安全进入小鸟购物系统 · 消费者 / 商家 / 管理员通用入口"
  >
    <form class="login-form" autocomplete="on" @submit.prevent="submit">
      <label class="auth-field">
        <span class="auth-label">
          <span>IDENTIFIER / 账号</span>
          <span>01</span>
        </span>
        <input
          v-model.trim="form.username"
          class="auth-input"
          type="text"
          name="username"
          placeholder="请输入用户名"
          autocomplete="username"
        />
      </label>

      <label class="auth-field">
        <span class="auth-label">
          <span>PASSCODE / 密码</span>
          <router-link to="/forgot-password">FORGOT?</router-link>
        </span>
        <input
          v-model="form.password"
          class="auth-input"
          type="password"
          name="password"
          placeholder="请输入密码"
          autocomplete="current-password"
        />
      </label>

      <p v-if="error" class="auth-error">{{ error }}</p>

      <button class="auth-submit" type="submit" :disabled="loading" title="登录">
        <span>{{ loading ? 'AUTHENTICATING…' : 'INITIALIZE UPLINK' }}</span>
        <span class="arrow">→</span>
      </button>

      <div class="auth-trust">
        <span class="trust-pill"><i />JWT SESSION</span>
        <span class="trust-pill"><i />BCRYPT</span>
        <span class="trust-pill"><i />TLS 1.3</span>
      </div>

      <div class="auth-links">
        <router-link to="/register">CREATE IDENTITY</router-link>
        <router-link to="/">BACK TO STORE</router-link>
      </div>
    </form>
  </AuthShell>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AuthShell from '../../components/auth/AuthShell.vue'
import { authApi } from '../../api/shop'
import { saveSession } from '../../store/session'

/**
 * 登录页：深色极光 + 玻璃卡片视觉，登录成功后优先回到被拦截的页面。
 */
const router = useRouter()
const route = useRoute()
const loading = ref(false)
const error = ref('')
const form = reactive({ username: '', password: '' })

function safeRedirect(): string | null {
  const value = route.query.redirect
  if (typeof value !== 'string' || !value.startsWith('/') || value.startsWith('//')) {
    return null
  }
  // 避免绕回登录页自身
  return value === '/login' ? null : value
}

function validate(): boolean {
  if (!form.username) {
    error.value = '请输入账号'
    return false
  }
  if (form.password.length < 6) {
    error.value = '密码至少 6 位'
    return false
  }
  error.value = ''
  return true
}

async function submit() {
  if (!validate()) {
    return
  }
  loading.value = true
  try {
    const result = await authApi.login(form.username, form.password)
    saveSession(result.token, result.user)
    ElMessage.success(`欢迎回来，${result.user.username}`)

    const redirect = safeRedirect()
    if (redirect) {
      router.replace(redirect)
    } else if (result.user.role === 'admin') {
      router.replace('/admin')
    } else if (result.user.role === 'merchant') {
      router.replace('/merchant')
    } else {
      router.replace('/')
    }
  } catch (e) {
    error.value = (e as Error).message || '登录失败，请稍后重试'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-form {
  margin-top: 4px;
}
</style>
