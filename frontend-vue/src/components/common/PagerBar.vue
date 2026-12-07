<template>
  <nav v-if="total > 0" class="pager" aria-label="分页">
    <button type="button" :disabled="pageNum <= 1" @click="go(pageNum - 1)">上一页</button>
    <button
      v-for="item in pages"
      :key="item.key"
      type="button"
      :class="{ active: item.page === pageNum }"
      :disabled="item.page === 0"
      @click="item.page && go(item.page)"
    >
      {{ item.label }}
    </button>
    <button type="button" :disabled="pageNum >= totalPages" @click="go(pageNum + 1)">下一页</button>
    <span class="total">共 {{ total }} 条</span>
  </nav>
</template>

<script setup lang="ts">
import { computed } from 'vue'

/** 轻量分页条：最多展示 5 个页码，中间用省略号占位 */
const props = defineProps<{ pageNum: number; pageSize: number; total: number }>()
const emit = defineEmits<{ change: [page: number] }>()

const totalPages = computed(() => Math.max(1, Math.ceil(props.total / props.pageSize)))

const pages = computed(() => {
  const current = props.pageNum
  const last = totalPages.value
  const result: { key: string; label: string; page: number }[] = []
  const start = Math.max(1, Math.min(current - 2, last - 4))
  const end = Math.min(last, start + 4)
  if (start > 1) {
    result.push({ key: 'first', label: '1', page: 1 })
    if (start > 2) {
      result.push({ key: 'gap-start', label: '…', page: 0 })
    }
  }
  for (let page = start; page <= end; page += 1) {
    result.push({ key: `p-${page}`, label: String(page), page })
  }
  if (end < last) {
    if (end < last - 1) {
      result.push({ key: 'gap-end', label: '…', page: 0 })
    }
    result.push({ key: 'last', label: String(last), page: last })
  }
  return result
})

function go(page: number) {
  if (page < 1 || page > totalPages.value || page === props.pageNum) {
    return
  }
  emit('change', page)
}
</script>

<style scoped>
.pager {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-top: 40px;
}

.pager button {
  min-width: 38px;
  height: 38px;
  padding: 0 12px;
  border-radius: 999px;
  border: 1px solid var(--line);
  background: var(--surface);
  color: var(--ink-2);
  font-size: 13px;
  cursor: pointer;
  transition: all 0.18s ease;
}

.pager button:hover:not(:disabled) {
  border-color: var(--ink);
  color: var(--ink);
}

.pager button.active {
  background: var(--ink);
  border-color: var(--ink);
  color: #fff;
}

.pager button:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.total {
  margin-left: 10px;
  font-size: 12px;
  color: var(--ink-3);
}
</style>
