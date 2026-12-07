<template>
  <div class="empty-state">
    <div class="mark">{{ mark }}</div>
    <h3>{{ title }}</h3>
    <p v-if="description">{{ description }}</p>
    <slot name="action">
      <button v-if="actionText" class="btn btn-primary btn-sm" type="button" @click="$emit('action')">
        {{ actionText }}
      </button>
    </slot>
  </div>
</template>

<script setup lang="ts">
/** 通用空状态：购物车为空、订单为空、无搜索结果等场景复用 */
withDefaults(
  defineProps<{
    title: string
    description?: string
    actionText?: string
    mark?: string
  }>(),
  { mark: '◡̈' },
)

defineEmits<{ action: [] }>()
</script>

<style scoped>
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 76px 20px;
  text-align: center;
}

.mark {
  width: 92px;
  height: 92px;
  display: grid;
  place-items: center;
  border-radius: 50%;
  background: radial-gradient(circle at 32% 28%, rgba(255, 255, 255, 0.08), rgba(5, 7, 11, 0.5));
  border: 1px solid var(--line);
  font-size: 30px;
  color: var(--ink-3);
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.08);
}

h3 {
  font-family: var(--font-display);
  font-size: 20px;
}

p {
  max-width: 340px;
  color: var(--ink-3);
  font-size: 13px;
  line-height: 1.8;
}
</style>
