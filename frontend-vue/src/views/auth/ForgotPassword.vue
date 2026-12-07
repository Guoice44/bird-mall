<template>
  <AuthShell
    eyebrow="AURA.RECOVERY"
    title="Recover Access"
    subtitle="通过注册邮箱接收 6 位验证码，验证后设置新的登录密码"
  >
    <div class="auth-steps">
      <span class="auth-step" :class="{ active: step === 'email', done: step === 'reset' }">
        <b>01</b> VERIFY EMAIL
      </span>
      <span class="step-line" />
      <span class="auth-step" :class="{ active: step === 'reset' }">
        <b>02</b> RESET PASSCODE
      </span>
    </div>

    <form v-if="step === 'email'" class="recover-form" @submit.prevent="sendCode">
      <label class="auth-field">
        <span class="auth-label">
          <span>EMAIL / 注册邮箱</span>
          <span>01</span>
        </span>
        <input
          v-model.trim="email"
          class="auth-input"
          type="email"
          placeholder="请输入注册时填写的邮箱"
          autocomplete="email"
        />
      </label>

      <p v-if="error" class="auth-error">{{ error }}</p>

      <button class="auth-submit" type="submit" :disabled="sending">
        <span>{{ sending ? 'TRANSMITTING…' : 'SEND CODE' }}</span>
        <span class="arrow">→</span>
      </button>

      <p class="auth-hint">验证码 10 分钟内有效；同一邮箱 60 秒内只能发送一次。</p>
    </form>

    <form v-else class="recover-form" @submit.prevent="submitReset">
      <div class="auth-email-row">
        <span class="row-label">CODE SENT TO</span>
        <strong>{{ email }}</strong>
        <button class="row-change" type="button" @click="backToEmail">CHANGE</button>
      </div>

      <label class="auth-field">
        <span class="auth-label">
          <span>VERIFICATION / 邮箱验证码</span>
          <span>02</span>
        </span>
        <div class="auth-code-row">
          <input
            v-model.trim="code"
            class="auth-input code-input"
            type="text"
            inputmode="numeric"
            maxlength="6"
            placeholder="6 位数字"
            autocomplete="one-time-code"
          />
          <button class="auth-code-btn" type="button" :disabled="countdown > 0 || sending" @click="sendCode">
            {{ countdown > 0 ? `${countdown}s` : 'RESEND' }}
          </button>
        </div>
      </label>

      <label class="auth-field">
        <span class="auth-label"><span>NEW PASSCODE / 新密码</span><span>03</span></span>
        <input
          v-model="newPassword"
          class="auth-input"
          type="password"
          placeholder="6~20 位"
          autocomplete="new-password"
        />
      </label>

      <label class="auth-field">
        <span class="auth-label"><span>CONFIRM / 确认新密码</span><span>04</span></span>
        <input
          v-model="confirmPassword"
          class="auth-input"
          type="password"
          placeholder="再次输入新密码"
          autocomplete="new-password"
        />
      </label>

      <div v-if="devMode" class="auth-dev-note">
        <strong>DEV MODE</strong>
        未配置 SMTP 授权码，验证码已输出到后端控制台（`backend-run.log` 搜索 `DEV MODE`）。
      </div>

      <p v-if="error" class="auth-error">{{ error }}</p>

      <button class="auth-submit" type="submit" :disabled="submitting">
        <span>{{ submitting ? 'RESETTING…' : 'RESET ACCESS' }}</span>
        <span class="arrow">→</span>
      </button>
    </form>

    <div class="auth-links">
      <router-link to="/login">BACK TO SIGN IN</router-link>
      <router-link to="/">BACK TO STORE</router-link>
    </div>
  </AuthShell>
</template>

<script setup lang="ts">
import { onBeforeUnmount, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AuthShell from '../../components/auth/AuthShell.vue'
import { passwordApi } from '../../api/shop'

/**
 * 找回密码：邮箱验证码两步流程，视觉与登录/注册共用深色认证外壳。
 */
const router = useRouter()

const step = ref<'email' | 'reset'>('email')
const email = ref('')
const code = ref('')
const newPassword = ref('')
const confirmPassword = ref('')
const error = ref('')
const sending = ref(false)
const submitting = ref(false)
const devMode = ref(false)
const countdown = ref(0)
let timer: number | undefined

function startCountdown(seconds: number) {
  countdown.value = Math.max(1, seconds)
  if (timer) {
    window.clearInterval(timer)
  }
  timer = window.setInterval(() => {
    countdown.value -= 1
    if (countdown.value <= 0) {
      window.clearInterval(timer)
      timer = undefined
    }
  }, 1000)
}

async function sendCode() {
  const value = email.value.trim()
  if (!/^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/.test(value)) {
    error.value = '请输入正确的邮箱地址'
    return
  }
  error.value = ''
  sending.value = true
  try {
    const result = await passwordApi.sendCode(value)
    devMode.value = result.devMode
    startCountdown(result.resendSeconds || 60)
    if (step.value === 'email') {
      step.value = 'reset'
    }
    ElMessage.success(result.devMode ? '验证码已生成，请查看后端控制台' : '验证码已发送，请查收邮箱')
  } catch (e) {
    error.value = (e as Error).message || '发送失败，请稍后重试'
  } finally {
    sending.value = false
  }
}

function backToEmail() {
  step.value = 'email'
  code.value = ''
  newPassword.value = ''
  confirmPassword.value = ''
  error.value = ''
}

async function submitReset() {
  if (!/^\d{6}$/.test(code.value)) {
    error.value = '请输入 6 位数字验证码'
    return
  }
  if (newPassword.value.length < 6 || newPassword.value.length > 20) {
    error.value = '新密码长度需为 6~20 位'
    return
  }
  if (newPassword.value !== confirmPassword.value) {
    error.value = '两次输入的新密码不一致'
    return
  }
  error.value = ''
  submitting.value = true
  try {
    await passwordApi.reset(email.value.trim(), code.value, newPassword.value)
    ElMessage.success('密码已重置，请使用新密码登录')
    router.push('/login')
  } catch (e) {
    error.value = (e as Error).message || '重置失败，请稍后重试'
  } finally {
    submitting.value = false
  }
}

onBeforeUnmount(() => {
  if (timer) {
    window.clearInterval(timer)
  }
})
</script>

<style scoped>
.recover-form {
  margin-top: 2px;
}

.auth-steps {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 24px;
  font-family: 'JetBrains Mono', 'SFMono-Regular', Consolas, monospace;
  font-size: 9px;
  letter-spacing: 0.14em;
  color: rgba(255, 255, 255, 0.28);
}

.auth-step {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  white-space: nowrap;
}

.auth-step b {
  display: grid;
  place-items: center;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  border: 1px solid rgba(255, 255, 255, 0.14);
  font-weight: 500;
  font-size: 8px;
}

.auth-step.active {
  color: rgba(255, 255, 255, 0.9);
}

.auth-step.active b {
  border-color: rgba(180, 220, 255, 0.8);
  background: rgba(160, 205, 255, 0.16);
  color: #fff;
}

.auth-step.done {
  color: rgba(255, 255, 255, 0.55);
}

.step-line {
  flex: 1;
  height: 1px;
  background: rgba(255, 255, 255, 0.1);
}

.auth-hint {
  margin: 14px 0 0;
  text-align: center;
  font-size: 10px;
  line-height: 1.8;
  color: rgba(255, 255, 255, 0.32);
}

.auth-email-row {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
  margin-top: 20px;
  padding: 12px 14px;
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.08);
  background: rgba(255, 255, 255, 0.035);
  font-size: 11px;
}

.row-label {
  font-family: 'JetBrains Mono', 'SFMono-Regular', Consolas, monospace;
  font-size: 8px;
  letter-spacing: 0.14em;
  color: rgba(255, 255, 255, 0.35);
}

.auth-email-row strong {
  color: rgba(255, 255, 255, 0.85);
  font-weight: 500;
  word-break: break-all;
}

.row-change {
  margin-left: auto;
  border: 0;
  background: transparent;
  color: rgba(180, 215, 255, 0.85);
  font-family: 'JetBrains Mono', 'SFMono-Regular', Consolas, monospace;
  font-size: 9px;
  letter-spacing: 0.1em;
  cursor: pointer;
}

.auth-code-row {
  display: flex;
  gap: 8px;
}

.code-input {
  flex: 1;
  letter-spacing: 0.3em;
  font-variant-numeric: tabular-nums;
}

.auth-code-btn {
  flex-shrink: 0;
  min-width: 88px;
  height: 52px;
  padding: 0 14px;
  border-radius: 14px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  background: rgba(255, 255, 255, 0.045);
  color: rgba(255, 255, 255, 0.65);
  font-family: 'JetBrains Mono', 'SFMono-Regular', Consolas, monospace;
  font-size: 9px;
  letter-spacing: 0.1em;
  cursor: pointer;
  transition: border-color 0.2s ease, color 0.2s ease;
}

.auth-code-btn:hover:not(:disabled) {
  border-color: rgba(160, 205, 255, 0.5);
  color: #fff;
}

.auth-code-btn:disabled {
  opacity: 0.45;
  cursor: not-allowed;
}

.auth-dev-note {
  margin-top: 16px;
  padding: 11px 13px;
  border-radius: 12px;
  border: 1px solid rgba(255, 190, 90, 0.25);
  background: rgba(255, 170, 60, 0.08);
  color: rgba(255, 218, 160, 0.9);
  font-size: 11px;
  line-height: 1.8;
}

.auth-dev-note strong {
  margin-right: 6px;
  font-family: 'JetBrains Mono', 'SFMono-Regular', Consolas, monospace;
  font-size: 9px;
  letter-spacing: 0.12em;
  color: #ffcf86;
}

@media (max-width: 520px) {
  .auth-code-row {
    flex-direction: column;
  }

  .auth-code-btn {
    width: 100%;
    height: 44px;
  }
}
</style>
