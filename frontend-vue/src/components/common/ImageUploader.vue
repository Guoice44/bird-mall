<template>
  <div class="image-uploader" :class="{ compact, 'has-image': !!modelValue }">
    <div class="dropzone" @click="pick">
      <img
        v-if="modelValue"
        :src="previewUrl"
        alt="已上传图片"
        class="preview-img"
        @error="onImageError"
      />
      <div v-else class="placeholder">
        <svg viewBox="0 0 24 24" width="26" height="26" fill="none" stroke="currentColor" stroke-width="1.5">
          <path d="M12 16V4M7 9l5-5 5 5" stroke-linecap="round" stroke-linejoin="round" />
          <path d="M4 15v3a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-3" stroke-linecap="round" />
        </svg>
        <span v-if="!compact">点击上传本地图片</span>
        <small v-if="!compact">JPG / PNG / WEBP / GIF，≤ {{ maxSizeMb }}MB</small>
      </div>

      <div v-if="modelValue" class="overlay">
        <button type="button" @click.stop="pick">{{ uploading ? '上传中…' : '更换' }}</button>
        <button type="button" class="danger" @click.stop="clear">移除</button>
      </div>

      <div v-if="uploading" class="loading">
        <span class="spinner" />
        <span v-if="!compact">上传中…</span>
      </div>
    </div>

    <input ref="fileInput" type="file" accept="image/*" hidden @change="onFileChange" />
    <p v-if="showHint && !compact" class="hint">{{ hint }}</p>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { uploadApi } from '../../api/shop'
import { resolveImage, setImageFallback } from '../../utils/format'

/**
 * 本地图片上传组件。
 *
 * - 选择文件后直接上传到后端 /upload/image，返回 /uploads/... 相对地址；
 * - 前端通过 Vite /uploads 代理读取，同一局域网其它电脑也能访问；
 * - 支持预览、更换、移除；商品主图和营业执照复用同一组件。
 */
const props = withDefaults(
  defineProps<{
    modelValue: string
    type?: 'products' | 'licenses' | 'misc'
    maxSizeMb?: number
    compact?: boolean
    hint?: string
    showHint?: boolean
  }>(),
  {
    type: 'products',
    maxSizeMb: 5,
    compact: false,
    hint: '',
    showHint: true,
  },
)

const emit = defineEmits<{ 'update:modelValue': [value: string] }>()
const fileInput = ref<HTMLInputElement | null>(null)
const uploading = ref(false)

const previewUrl = computed(() => resolveImage(props.modelValue, props.type === 'licenses' ? '营业执照' : '商品图片', 0))

function pick() {
  if (uploading.value) return
  fileInput.value?.click()
}

function clear() {
  emit('update:modelValue', '')
}

function onImageError(event: Event) {
  setImageFallback(event, props.type === 'licenses' ? '营业执照' : '商品图片', 0)
}

async function onFileChange(event: Event) {
  const input = event.target as HTMLInputElement
  const file = input.files?.[0]
  input.value = ''
  if (!file) return

  if (!file.type.startsWith('image/')) {
    ElMessage.warning('请选择图片文件')
    return
  }
  if (file.size > props.maxSizeMb * 1024 * 1024) {
    ElMessage.warning(`图片不能超过 ${props.maxSizeMb}MB`)
    return
  }

  uploading.value = true
  try {
    const result = await uploadApi.image(file, props.type)
    emit('update:modelValue', result.url)
    ElMessage.success('图片已上传')
  } catch (error) {
    ElMessage.error((error as Error).message || '图片上传失败')
  } finally {
    uploading.value = false
  }
}
</script>

<style scoped>
.image-uploader {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.dropzone {
  position: relative;
  width: 100%;
  min-height: 170px;
  display: grid;
  place-items: center;
  overflow: hidden;
  border: 1px dashed var(--line-strong);
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.04);
  color: var(--ink-3);
  cursor: pointer;
  transition: border-color 0.2s ease, background 0.2s ease;
}

.dropzone:hover {
  border-color: rgba(169, 210, 255, 0.65);
  background: rgba(255, 255, 255, 0.07);
}

html[data-theme='light'] .dropzone {
  background: rgba(255, 255, 255, 0.72);
}

html[data-theme='light'] .dropzone:hover {
  border-color: rgba(37, 99, 235, 0.45);
  background: #ffffff;
}

.preview-img {
  width: 100%;
  height: 170px;
  object-fit: cover;
  display: block;
}

.placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 24px;
  text-align: center;
}

.placeholder span {
  font-size: 13px;
  color: var(--ink-2);
}

.placeholder small {
  font-family: var(--font-mono);
  font-size: 9px;
  letter-spacing: 0.08em;
  color: var(--ink-3);
}

.overlay {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  background: rgba(5, 7, 11, 0.55);
  opacity: 0;
  transition: opacity 0.2s ease;
}

.dropzone:hover .overlay,
.has-image .overlay:focus-within {
  opacity: 1;
}

.overlay button {
  height: 32px;
  padding: 0 14px;
  border: 1px solid rgba(255, 255, 255, 0.35);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.12);
  color: #ffffff;
  font-size: 12px;
  cursor: pointer;
  backdrop-filter: blur(8px);
}

.overlay button:hover {
  background: rgba(255, 255, 255, 0.22);
}

.overlay button.danger {
  border-color: rgba(255, 120, 120, 0.45);
  color: #ffd0d0;
}

.loading {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  background: rgba(5, 7, 11, 0.55);
  color: #ffffff;
  font-size: 12px;
  backdrop-filter: blur(6px);
}

.spinner {
  width: 18px;
  height: 18px;
  border-radius: 50%;
  border: 2px solid rgba(255, 255, 255, 0.25);
  border-top-color: #ffffff;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

.hint {
  margin: 0;
  font-size: 11px;
  line-height: 1.7;
  color: var(--ink-3);
}

/* 图片列表里的紧凑模式 */
.compact {
  width: 92px;
}

.compact .dropzone {
  width: 92px;
  height: 92px;
  min-height: 92px;
  border-radius: 12px;
}

.compact .preview-img {
  width: 92px;
  height: 92px;
}

.compact .placeholder {
  padding: 0;
}

.compact .placeholder svg {
  width: 22px;
  height: 22px;
}

.compact .overlay {
  flex-direction: column;
  gap: 4px;
}

.compact .overlay button {
  height: 22px;
  padding: 0 8px;
  font-size: 10px;
}
</style>
