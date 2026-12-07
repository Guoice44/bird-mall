<template>
  <div class="shop-page">
    <AppHeader />

    <main class="container">
      <header class="profile-head">
        <div>
          <nav class="crumb">
            <router-link to="/">首页</router-link><span>/</span><span>个人中心</span>
          </nav>
          <h1>个人中心</h1>
        </div>
      </header>

      <div class="profile-layout">
        <aside class="side card">
          <div class="avatar-block">
            <div class="avatar-wrap">
              <img v-if="profile.avatar" :src="profile.avatar" alt="头像" />
              <span v-else class="avatar-fallback">{{ profile.username.slice(0, 1) }}</span>
              <input ref="fileInput" type="file" accept="image/*" hidden @change="onAvatarChange" />
            </div>
            <button class="btn btn-sm btn-ghost" type="button" :disabled="uploading" @click="fileInput?.click()">
              {{ uploading ? '上传中…' : '更换头像' }}
            </button>
            <div class="avatar-tip">支持 jpg / png / webp，≤ 5MB</div>
            <input v-model="avatarUrl" class="avatar-url" placeholder="或粘贴图片外链回车保存" @keyup.enter="saveAvatarUrl" />
          </div>

          <div class="side-nav">
            <button
              v-for="tab in tabs"
              :key="tab.value"
              type="button"
              :class="{ active: activeTab === tab.value }"
              @click="activeTab = tab.value"
            >
              {{ tab.label }}
              <span v-if="tab.value === 'address'">{{ addresses.length }}</span>
            </button>
          </div>

          <div class="side-meta">
            <span class="tag tag-gold">{{ profile.roleLabel || '消费者' }}</span>
            <p>账号 {{ profile.username }}</p>
            <p v-if="profile.createTime">加入于 {{ String(profile.createTime).slice(0, 10) }}</p>
          </div>
        </aside>

        <section class="content">
          <!-- 基本资料 -->
          <div v-if="activeTab === 'info'" class="panel card">
            <h3>基本资料</h3>
            <div class="info-grid">
              <div class="info-item">
                <span>用户名</span>
                <strong>{{ profile.username }}</strong>
              </div>
              <div class="info-item">
                <span>身份</span>
                <strong>{{ profile.roleLabel || '消费者' }}</strong>
              </div>
              <div class="info-item">
                <span>绑定邮箱</span>
                <strong>{{ profile.email || '未绑定' }}</strong>
              </div>
              <div class="info-item">
                <span>注册时间</span>
                <strong>{{ formatDate(profile.createTime, false) || '—' }}</strong>
              </div>
            </div>

            <hr class="divider" />

            <form class="form-inline" @submit.prevent="savePhone">
              <label class="field">
                <span>手机号</span>
                <input v-model.trim="phone" maxlength="11" placeholder="请输入 11 位手机号" />
              </label>
              <button class="btn btn-primary" type="submit" :disabled="savingPhone">保存</button>
            </form>

            <form class="form-inline" @submit.prevent="saveEmail">
              <label class="field">
                <span>邮箱（用于找回密码）</span>
                <input v-model.trim="email" type="email" placeholder="请输入常用邮箱" />
              </label>
              <button class="btn btn-outline" type="submit" :disabled="savingEmail">保存</button>
            </form>
          </div>

          <!-- 密码 -->
          <div v-if="activeTab === 'password'" class="panel card">
            <h3>账号安全</h3>
            <p class="panel-tip">建议定期更换密码；修改后其他设备的登录状态仍然有效（JWT 无状态）。</p>
            <form class="form-stack" @submit.prevent="savePassword">
              <label class="field">
                <span>当前密码</span>
                <input v-model="passwordForm.oldPassword" type="password" placeholder="请输入当前密码" />
              </label>
              <label class="field">
                <span>新密码</span>
                <input v-model="passwordForm.newPassword" type="password" placeholder="6~20 位" />
              </label>
              <label class="field">
                <span>确认新密码</span>
                <input v-model="passwordForm.confirm" type="password" placeholder="再次输入新密码" />
              </label>
              <button class="btn btn-brand" type="submit" :disabled="savingPassword">
                {{ savingPassword ? '保存中…' : '更新密码' }}
              </button>
            </form>
          </div>

          <!-- 地址 -->
          <div v-if="activeTab === 'address'" class="panel card">
            <div class="panel-head">
              <h3>收货地址</h3>
              <button class="btn btn-sm btn-outline" type="button" @click="openForm()">+ 新增地址</button>
            </div>

            <div v-if="addresses.length" class="address-list">
              <div v-for="address in addresses" :key="address.addressId" class="address-item" :class="{ active: form.editingId === address.addressId }">
                <div class="address-info">
                  <div class="line1">
                    <strong>{{ address.receiverName }}</strong>
                    <span>{{ address.receiverPhone }}</span>
                    <span v-if="address.isDefault === 1" class="tag tag-brand">默认</span>
                  </div>
                  <p>{{ address.receiverAddress }}</p>
                </div>
                <div class="address-actions">
                  <button class="link-btn" type="button" @click="openForm(address)">编辑</button>
                  <button v-if="address.isDefault !== 1" class="link-btn" type="button" @click="setDefault(address)">设为默认</button>
                  <button class="link-btn danger" type="button" @click="removeAddress(address)">删除</button>
                </div>
              </div>
            </div>

            <div v-else class="address-empty">还没有收货地址，点击右上角新增一个吧</div>

            <transition name="fade">
              <form v-if="form.visible" class="address-form" @submit.prevent="saveAddress">
                <div class="two-col">
                  <label class="field">
                    <span>收货人</span>
                    <input v-model.trim="form.receiverName" placeholder="姓名" />
                  </label>
                  <label class="field">
                    <span>手机号</span>
                    <input v-model.trim="form.receiverPhone" maxlength="11" placeholder="11 位手机号" />
                  </label>
                </div>
                <label class="field">
                  <span>详细地址</span>
                  <textarea v-model.trim="form.receiverAddress" rows="2" placeholder="省市区 + 街道门牌号" />
                </label>
                <label class="inline-check">
                  <input v-model="form.isDefault" type="checkbox" />设为默认地址
                </label>
                <div class="form-actions">
                  <button class="btn btn-sm btn-outline" type="button" @click="form.visible = false">取消</button>
                  <button class="btn btn-sm btn-primary" type="submit" :disabled="savingAddress">保存</button>
                </div>
              </form>
            </transition>
          </div>
        </section>
      </div>
    </main>

    <AppFooter />
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import AppHeader from '../../components/layout/AppHeader.vue'
import AppFooter from '../../components/layout/AppFooter.vue'
import { addressApi, userApi } from '../../api/shop'
import { authApi } from '../../api/shop'
import { updateUser } from '../../store/session'
import type { User, UserAddress } from '../../types'
import { formatDate } from '../../utils/format'

/**
 * 个人中心：基本资料 / 账号安全 / 收货地址。
 */
const activeTab = ref('info')
const tabs = [
  { value: 'info', label: '基本资料' },
  { value: 'password', label: '账号安全' },
  { value: 'address', label: '收货地址' },
]

const profile = ref<User>({ userId: 0, username: '', role: 'consumer', roleLabel: '消费者' })
const phone = ref('')
const savingPhone = ref(false)
const email = ref('')
const savingEmail = ref(false)

const avatarUrl = ref('')
const uploading = ref(false)
const fileInput = ref<HTMLInputElement | null>(null)

const passwordForm = reactive({ oldPassword: '', newPassword: '', confirm: '' })
const savingPassword = ref(false)

const addresses = ref<UserAddress[]>([])
const savingAddress = ref(false)
const form = reactive({
  visible: false,
  editingId: 0,
  receiverName: '',
  receiverPhone: '',
  receiverAddress: '',
  isDefault: false,
})

async function loadProfile() {
  try {
    const user = await authApi.info()
    profile.value = user
    phone.value = user.phone || ''
    email.value = user.email || ''
    updateUser(user)
  } catch {
    /* ignore */
  }
}

async function loadAddresses() {
  addresses.value = await addressApi.list().catch(() => [])
}

async function onAvatarChange(event: Event) {
  const input = event.target as HTMLInputElement
  const file = input.files?.[0]
  if (!file) {
    return
  }
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.warning('图片不能超过 5MB')
    return
  }
  uploading.value = true
  try {
    const result = await userApi.uploadAvatar(file)
    profile.value.avatar = result.avatarUrl
    updateUser({ ...profile.value, avatar: result.avatarUrl })
    ElMessage.success('头像已更新')
  } catch {
    /* ignore */
  } finally {
    uploading.value = false
    input.value = ''
  }
}

async function saveAvatarUrl() {
  if (!avatarUrl.value.trim()) {
    return
  }
  try {
    const result = await userApi.updateAvatarByUrl(avatarUrl.value.trim())
    profile.value.avatar = result.avatarUrl
    updateUser({ ...profile.value, avatar: result.avatarUrl })
    ElMessage.success('头像已更新')
    avatarUrl.value = ''
  } catch {
    /* ignore */
  }
}

async function savePhone() {
  if (!/^1[3-9]\d{9}$/.test(phone.value)) {
    ElMessage.warning('请输入正确的 11 位手机号')
    return
  }
  savingPhone.value = true
  try {
    await userApi.updatePhone(phone.value)
    profile.value.phone = phone.value
    updateUser({ ...profile.value })
    ElMessage.success('手机号已更新')
  } catch {
    /* ignore */
  } finally {
    savingPhone.value = false
  }
}

async function saveEmail() {
  if (!/^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/.test(email.value)) {
    ElMessage.warning('请输入正确的邮箱地址')
    return
  }
  savingEmail.value = true
  try {
    await userApi.updateEmail(email.value)
    profile.value.email = email.value
    updateUser({ ...profile.value })
    ElMessage.success('邮箱已更新，可用于找回密码')
  } catch {
    /* ignore */
  } finally {
    savingEmail.value = false
  }
}

async function savePassword() {
  if (passwordForm.newPassword.length < 6) {
    ElMessage.warning('新密码至少 6 位')
    return
  }
  if (passwordForm.newPassword !== passwordForm.confirm) {
    ElMessage.warning('两次输入的新密码不一致')
    return
  }
  savingPassword.value = true
  try {
    await userApi.changePassword(passwordForm.oldPassword, passwordForm.newPassword)
    ElMessage.success('密码已更新')
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirm = ''
  } catch {
    /* ignore */
  } finally {
    savingPassword.value = false
  }
}

function openForm(address?: UserAddress) {
  form.visible = true
  form.editingId = address?.addressId || 0
  form.receiverName = address?.receiverName || ''
  form.receiverPhone = address?.receiverPhone || ''
  form.receiverAddress = address?.receiverAddress || ''
  form.isDefault = address ? address.isDefault === 1 : addresses.value.length === 0
}

async function saveAddress() {
  if (!form.receiverName || !form.receiverPhone || !form.receiverAddress) {
    ElMessage.warning('请填写完整的收货信息')
    return
  }
  if (!/^1[3-9]\d{9}$/.test(form.receiverPhone)) {
    ElMessage.warning('手机号格式不正确')
    return
  }
  savingAddress.value = true
  try {
    const payload = {
      receiverName: form.receiverName,
      receiverPhone: form.receiverPhone,
      receiverAddress: form.receiverAddress,
      isDefault: form.isDefault ? 1 : 0,
    }
    if (form.editingId) {
      await addressApi.update({ addressId: form.editingId, ...payload })
    } else {
      await addressApi.add(payload)
    }
    await loadAddresses()
    form.visible = false
    ElMessage.success('地址已保存')
  } catch {
    /* ignore */
  } finally {
    savingAddress.value = false
  }
}

async function setDefault(address: UserAddress) {
  await addressApi.setDefault(address.addressId)
  await loadAddresses()
  ElMessage.success('默认地址已更新')
}

async function removeAddress(address: UserAddress) {
  try {
    await ElMessageBox.confirm('确认删除该收货地址？', '删除地址', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning',
    })
  } catch {
    return
  }
  await addressApi.remove(address.addressId)
  await loadAddresses()
  ElMessage.success('地址已删除')
}

onMounted(async () => {
  await Promise.all([loadProfile(), loadAddresses()])
})
</script>

<style scoped>
.shop-page {
  min-height: 100vh;
}

.profile-head {
  padding: 8px 0 22px;
  border-bottom: 1px solid var(--line);
}

.crumb {
  display: flex;
  gap: 8px;
  font-size: 12px;
  color: var(--ink-3);
}

.crumb a:hover {
  color: var(--brand);
}

.profile-head h1 {
  margin-top: 10px;
  font-family: var(--font-display);
  font-size: 32px;
  letter-spacing: 0.04em;
}

.profile-layout {
  display: grid;
  grid-template-columns: 280px 1fr;
  gap: 24px;
  margin-top: 28px;
  align-items: start;
}

.side {
  padding: 24px;
  display: flex;
  flex-direction: column;
  gap: 20px;
  position: sticky;
  top: 96px;
}

.avatar-block {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  text-align: center;
}

.avatar-wrap {
  width: 88px;
  height: 88px;
  border-radius: 50%;
  overflow: hidden;
  border: 1px solid var(--line);
  background: var(--bg-deep);
  display: grid;
  place-items: center;
}

.avatar-wrap img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-fallback {
  font-family: var(--font-display);
  font-size: 30px;
  color: var(--ink-2);
}

.avatar-tip {
  font-size: 11px;
  color: var(--ink-3);
}

.avatar-url {
  width: 100%;
  height: 34px;
  padding: 0 10px;
  border: 1px solid var(--line);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.04);
  color: var(--ink);
  font-size: 11px;
  outline: none;
}

.avatar-url::placeholder {
  color: var(--ink-4);
}

.avatar-url:focus {
  border-color: rgba(169, 210, 255, 0.6);
}

.side-nav {
  display: flex;
  flex-direction: column;
  gap: 4px;
  border-top: 1px solid var(--line);
  padding-top: 16px;
}

.side-nav button {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 12px;
  border: 0;
  border-radius: 10px;
  background: transparent;
  font-size: 13px;
  color: var(--ink-2);
  cursor: pointer;
  text-align: left;
  transition: background 0.18s ease, color 0.18s ease;
}

.side-nav button:hover {
  background: var(--bg-deep);
}

.side-nav button.active {
  background: #ffffff;
  color: #05070b;
}

.side-nav button span {
  font-size: 11px;
  opacity: 0.7;
}

.side-meta {
  border-top: 1px dashed var(--line);
  padding-top: 14px;
  font-size: 11px;
  color: var(--ink-3);
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.content {
  min-width: 0;
}

.panel {
  padding: 26px 28px;
}

.panel h3 {
  font-size: 17px;
  margin-bottom: 16px;
}

.panel-tip {
  font-size: 12px;
  color: var(--ink-3);
  line-height: 1.8;
  margin-bottom: 18px;
}

.panel-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 18px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 12px;
}

.info-item {
  padding: 14px 16px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.035);
  border: 1px solid var(--line);
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.info-item span {
  font-size: 11px;
  color: var(--ink-3);
}

.info-item strong {
  font-size: 14px;
}

.form-inline {
  display: flex;
  align-items: flex-end;
  gap: 14px;
}

.form-inline .field {
  flex: 1;
  max-width: 320px;
}

.form-inline .btn {
  height: 44px;
}

.form-stack {
  display: flex;
  flex-direction: column;
  gap: 16px;
  max-width: 420px;
}

.form-stack .btn {
  height: 46px;
  margin-top: 4px;
}

.address-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.address-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 16px 18px;
  border: 1px solid var(--line);
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.035);
}

.address-item.active {
  border-color: var(--brand);
}

.line1 {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 13px;
}

.address-info p {
  margin-top: 6px;
  font-size: 12px;
  color: var(--ink-3);
}

.address-actions {
  display: flex;
  gap: 12px;
  flex-shrink: 0;
}

.link-btn {
  border: 0;
  background: transparent;
  color: var(--ink-3);
  font-size: 12px;
  cursor: pointer;
}

.link-btn:hover {
  color: var(--ink);
}

.link-btn.danger:hover {
  color: var(--brand);
}

.address-empty {
  padding: 28px;
  border: 1px dashed var(--line-strong);
  border-radius: 14px;
  text-align: center;
  font-size: 12px;
  color: var(--ink-3);
}

.address-form {
  margin-top: 18px;
  padding: 18px;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.035);
  border: 1px solid var(--line);
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.two-col {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.inline-check {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: var(--ink-2);
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

@media (max-width: 900px) {
  .profile-layout {
    grid-template-columns: 1fr;
  }

  .side {
    position: static;
  }

  .info-grid,
  .two-col {
    grid-template-columns: 1fr;
  }
}
</style>
