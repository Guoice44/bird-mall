<template>
  <AuthShell
    eyebrow="AURA.REGISTRY"
    title="Create Identity"
    subtitle="创建小鸟购物系统账号 · 选择身份后即可开始"
  >
    <form class="register-form" autocomplete="on" @submit.prevent="submit">
      <div class="auth-roles">
        <button
          v-for="item in roleOptions"
          :key="item.value"
          type="button"
          class="auth-role"
          :class="{ active: form.role === item.value }"
          @click="form.role = item.value"
        >
          <span class="role-code">{{ item.code }}</span>
          <span class="role-copy">
            <strong>{{ item.label }}</strong>
            <small>{{ item.desc }}</small>
          </span>
        </button>
      </div>

      <label class="auth-field">
        <span class="auth-label"><span>USERNAME / 用户名</span><span>01</span></span>
        <input
          v-model.trim="form.username"
          class="auth-input"
          type="text"
          placeholder="3~15 位字母、数字或下划线"
          autocomplete="username"
        />
      </label>

      <label class="auth-field">
        <span class="auth-label"><span>EMAIL / 邮箱</span><span>02</span></span>
        <input
          v-model.trim="form.email"
          class="auth-input"
          type="email"
          placeholder="用于找回密码，例如 you@qq.com"
          autocomplete="email"
        />
      </label>

      <label class="auth-field">
        <span class="auth-label"><span>PHONE / 手机号</span><span>03</span></span>
        <input
          v-model.trim="form.phone"
          class="auth-input"
          type="tel"
          maxlength="11"
          placeholder="11 位手机号，用于接收订单通知"
          autocomplete="tel"
        />
      </label>

      <label class="auth-field">
        <span class="auth-label"><span>PASSCODE / 密码</span><span>04</span></span>
        <input
          v-model="form.password"
          class="auth-input"
          type="password"
          placeholder="6~20 位"
          autocomplete="new-password"
        />
      </label>

      <label class="auth-field">
        <span class="auth-label"><span>CONFIRM / 确认密码</span><span>05</span></span>
        <input
          v-model="form.confirm"
          class="auth-input"
          type="password"
          placeholder="再次输入密码"
          autocomplete="new-password"
        />
      </label>

      <p v-if="error" class="auth-error">{{ error }}</p>

      <button class="auth-submit" type="submit" :disabled="loading">
        <span>{{ loading ? 'CREATING…' : 'CREATE IDENTITY' }}</span>
        <span class="arrow">→</span>
      </button>

      <div class="auth-trust">
        <span class="trust-pill"><i />BCRYPT</span>
        <span class="trust-pill"><i />VERIFIED</span>
        <span class="trust-pill"><i />NO SPAM</span>
      </div>

      <div class="auth-links">
        <router-link to="/login">ALREADY ENROLLED? SIGN IN</router-link>
        <router-link to="/">BACK TO STORE</router-link>
      </div>
    </form>
  </AuthShell>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AuthShell from '../../components/auth/AuthShell.vue'
import { authApi } from '../../api/shop'
import { saveSession } from '../../store/session'

/**
 * 注册页：与登录页共用深色认证外壳。
 * 注册成功后自动登录：消费者回商城，商家进工作台等待审核。
 */
const router = useRouter()
const loading = ref(false)
const error = ref('')

const form = reactive({
  username: '',
  email: '',
  phone: '',
  password: '',
  confirm: '',
  role: 'consumer',
})

const roleOptions = [
  { value: 'consumer', code: '01', label: 'CONSUMER', desc: '消费者 · 逛店下单' },
  { value: 'merchant', code: '02', label: 'MERCHANT', desc: '商家 · 开店经营' },
]

function validate(): string {
  if (!/^[A-Za-z0-9_]{3,15}$/.test(form.username)) {
    return '用户名需为 3~15 位字母、数字或下划线'
  }
  if (!/^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/.test(form.email)) {
    return '请输入正确的邮箱地址（用于找回密码）'
  }
  if (!/^1[3-9]\d{9}$/.test(form.phone)) {
    return '请输入正确的 11 位手机号'
  }
  if (form.password.length < 6 || form.password.length > 20) {
    return '密码长度需为 6~20 位'
  }
  if (form.password !== form.confirm) {
    return '两次输入的密码不一致'
  }
  return ''
}

async function submit() {
  const message = validate()
  if (message) {
    error.value = message
    return
  }
  error.value = ''
  loading.value = true
  try {
    await authApi.register(form.username, form.password, form.role, form.phone, form.email)
    const result = await authApi.login(form.username, form.password)
    saveSession(result.token, result.user)
    ElMessage.success(form.role === 'merchant' ? '注册成功，请完善店铺资料等待审核' : '注册成功，开始挑选好物吧')
    router.push(form.role === 'merchant' ? '/merchant' : '/')
  } catch (e) {
    error.value = (e as Error).message || '注册失败，请稍后重试'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-form {
  margin-top: 2px;
}

.auth-roles {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
  margin-top: 20px;
}

.auth-role {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 12px;
  border-radius: 14px;
  border: 1px solid rgba(255, 255, 255, 0.09);
  background: rgba(255, 255, 255, 0.04);
  color: rgba(255, 255, 255, 0.55);
  text-align: left;
  cursor: pointer;
  transition: border-color 0.2s ease, background 0.2s ease, color 0.2s ease;
}

.auth-role:hover {
  border-color: rgba(255, 255, 255, 0.2);
}

.auth-role.active {
  border-color: rgba(160, 205, 255, 0.55);
  background: rgba(110, 165, 255, 0.12);
  color: #fff;
  box-shadow: 0 0 0 3px rgba(90, 150, 255, 0.1);
}

.role-code {
  font-family: 'JetBrains Mono', 'SFMono-Regular', Consolas, monospace;
  font-size: 9px;
  letter-spacing: 0.14em;
  color: rgba(255, 255, 255, 0.35);
}

.auth-role.active .role-code {
  color: rgba(200, 230, 255, 0.9);
}

.role-copy {
  display: flex;
  flex-direction: column;
  gap: 3px;
  min-width: 0;
}

.role-copy strong {
  font-size: 10px;
  letter-spacing: 0.12em;
  font-weight: 600;
}

.role-copy small {
  font-size: 10px;
  color: rgba(255, 255, 255, 0.35);
  white-space: nowrap;
}

.auth-role.active .role-copy small {
  color: rgba(220, 238, 255, 0.62);
}
</style>
