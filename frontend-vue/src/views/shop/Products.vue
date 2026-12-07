<template>
  <div class="shop-page">
    <AppHeader />

    <main class="container">
      <nav class="crumb">
        <router-link to="/">首页</router-link>
        <span>/</span>
        <span>{{ pageTitle }}</span>
      </nav>

      <section class="list-head">
        <div>
          <h1>{{ pageTitle }}</h1>
          <p>{{ subtitle }}</p>
        </div>
        <div class="head-count">
          共 <strong>{{ total }}</strong> 件好物
        </div>
      </section>

      <div class="list-layout">
        <aside class="filters card">
          <div class="filter-block">
            <h4>商品分类</h4>
            <button class="filter-item" :class="{ active: !activeCategory }" type="button" @click="selectCategory(undefined)">
              全部商品
            </button>
            <div v-for="category in categories" :key="category.categoryId" class="filter-group">
              <button
                class="filter-item parent"
                :class="{ active: activeCategory === category.categoryId }"
                type="button"
                @click="selectCategory(category.categoryId)"
              >
                {{ category.categoryName }}
              </button>
              <div v-if="category.children?.length" class="filter-children">
                <button
                  v-for="child in category.children"
                  :key="child.categoryId"
                  class="filter-child"
                  :class="{ active: activeCategory === child.categoryId }"
                  type="button"
                  @click="selectCategory(child.categoryId)"
                >
                  {{ child.categoryName }}
                </button>
              </div>
            </div>
          </div>

          <div class="filter-block">
            <h4>排序方式</h4>
            <button
              v-for="option in sortOptions"
              :key="option.value"
              class="filter-item"
              :class="{ active: sort === option.value }"
              type="button"
              @click="selectSort(option.value)"
            >
              {{ option.label }}
            </button>
          </div>

          <div class="filter-tip">
            <span class="tag tag-gold">选品说明</span>
            <p>平台商品均需通过商家资质与商品审核后才会上架展示。</p>
          </div>
        </aside>

        <section class="results">
          <div class="toolbar">
            <div class="toolbar-left">
              <span class="tag">{{ sortLabel }}</span>
              <span v-if="keyword" class="tag tag-brand">搜索：{{ keyword }}</span>
            </div>
            <input v-model="searchInput" class="toolbar-search" type="search" placeholder="在当前结果中搜索" @keyup.enter="applySearch" />
          </div>

          <div v-if="loading" class="grid">
            <div v-for="i in 9" :key="i" class="skeleton card-skeleton" />
          </div>

          <template v-else-if="products.length">
            <div class="grid">
              <ProductCard v-for="product in products" :key="product.productId" :product="product" />
            </div>
            <PagerBar :page-num="pageNum" :page-size="pageSize" :total="total" @change="changePage" />
          </template>

          <EmptyState
            v-else
            title="没有找到相关商品"
            description="换个关键词或切换分类试试，也可以看看平台推荐"
            action-text="看看全部商品"
            @action="resetFilters"
          />
        </section>
      </div>
    </main>

    <AppFooter />
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import AppHeader from '../../components/layout/AppHeader.vue'
import AppFooter from '../../components/layout/AppFooter.vue'
import ProductCard from '../../components/product/ProductCard.vue'
import EmptyState from '../../components/common/EmptyState.vue'
import PagerBar from '../../components/common/PagerBar.vue'
import { categoryApi, productApi } from '../../api/shop'
import type { Category, Product } from '../../types'

/**
 * 商品列表 / 搜索结果页。
 * 筛选条件全部通过路由 query 同步，刷新页面或分享链接都能保持状态。
 */
const route = useRoute()
const router = useRouter()

const categories = ref<Category[]>([])
const products = ref<Product[]>([])
const loading = ref(true)
const total = ref(0)
const pageNum = ref(1)
const pageSize = 12
const searchInput = ref('')

const sortOptions = [
  { value: 'latest', label: '最新上架' },
  { value: 'priceAsc', label: '价格从低到高' },
  { value: 'priceDesc', label: '价格从高到低' },
]

const keyword = computed(() => (route.query.keyword as string) || '')
const activeCategory = computed(() => {
  const value = route.query.categoryId
  return value ? Number(value) : undefined
})
const sort = computed(() => (route.query.sort as string) || 'latest')

const currentCategoryName = computed(() => {
  const find = (nodes: Category[]): Category | undefined => {
    for (const node of nodes) {
      if (node.categoryId === activeCategory.value) {
        return node
      }
      const child = node.children ? find(node.children) : undefined
      if (child) {
        return child
      }
    }
    return undefined
  }
  return find(categories.value)?.categoryName
})

const pageTitle = computed(() => {
  if (keyword.value) {
    return `“${keyword.value}” 的搜索结果`
  }
  return currentCategoryName.value || '全部商品'
})

const subtitle = computed(() => {
  if (keyword.value) {
    return '按相关度与上架时间为你排序'
  }
  return '平台直采 · 商家直发 · 七天无理由退换'
})

const sortLabel = computed(() => sortOptions.find((item) => item.value === sort.value)?.label || '最新上架')

async function loadCategories() {
  try {
    categories.value = await categoryApi.tree()
  } catch {
    categories.value = []
  }
}

async function loadProducts() {
  loading.value = true
  try {
    const page = await productApi.list({
      keyword: keyword.value || undefined,
      categoryId: activeCategory.value,
      sort: sort.value,
      pageNum: pageNum.value,
      pageSize,
    })
    products.value = page.list
    total.value = page.total
    searchInput.value = keyword.value
  } catch {
    products.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function updateQuery(patch: Record<string, string | number | undefined>) {
  const query = { ...route.query, ...patch }
  Object.keys(query).forEach((key) => {
    if (query[key] === undefined || query[key] === '') {
      delete query[key]
    }
  })
  router.push({ path: '/products', query })
}

function selectCategory(categoryId?: number) {
  pageNum.value = 1
  updateQuery({ categoryId })
}

function selectSort(value: string) {
  pageNum.value = 1
  updateQuery({ sort: value === 'latest' ? undefined : value })
}

function applySearch() {
  pageNum.value = 1
  updateQuery({ keyword: searchInput.value.trim() || undefined })
}

function changePage(page: number) {
  pageNum.value = page
  loadProducts()
}

function resetFilters() {
  pageNum.value = 1
  router.push({ path: '/products' })
}

watch(
  () => route.query,
  () => {
    pageNum.value = 1
    loadProducts()
  },
)

onMounted(() => {
  loadCategories()
  loadProducts()
})
</script>

<style scoped>
.shop-page {
  min-height: 100vh;
}

.crumb {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 24px 0 12px;
  font-size: 12px;
  color: var(--ink-3);
}

.crumb a:hover {
  color: var(--brand);
}

.list-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  padding-bottom: 22px;
  border-bottom: 1px solid var(--line);
}

.list-head h1 {
  font-family: var(--font-display);
  font-size: 30px;
  letter-spacing: 0.04em;
}

.list-head p {
  margin-top: 8px;
  font-size: 12px;
  color: var(--ink-3);
  letter-spacing: 0.04em;
}

.head-count {
  font-size: 12px;
  color: var(--ink-3);
}

.head-count strong {
  color: var(--ink);
  font-family: var(--font-display);
  font-size: 18px;
}

.list-layout {
  display: grid;
  grid-template-columns: 236px 1fr;
  gap: 28px;
  margin-top: 28px;
}

.filters {
  align-self: start;
  position: sticky;
  top: 92px;
  padding: 20px 18px;
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.filter-block h4 {
  font-size: 12px;
  letter-spacing: 0.14em;
  color: var(--ink-3);
  margin-bottom: 10px;
}

.filter-group {
  margin-bottom: 4px;
}

.filter-item {
  display: block;
  width: 100%;
  padding: 8px 10px;
  border: 0;
  border-radius: 8px;
  background: transparent;
  text-align: left;
  font-size: 13px;
  color: var(--ink-2);
  cursor: pointer;
  transition: background 0.16s ease, color 0.16s ease;
}

.filter-item:hover {
  background: var(--bg-deep);
}

.filter-item.active {
  background: #ffffff;
  color: #05070b;
}

.filter-item.parent {
  font-weight: 600;
}

.filter-children {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  padding: 6px 0 4px 10px;
}

.filter-child {
  padding: 4px 10px;
  border-radius: 999px;
  border: 1px solid var(--line);
  background: rgba(255, 255, 255, 0.04);
  font-size: 11px;
  color: var(--ink-3);
  cursor: pointer;
}

.filter-child.active {
  border-color: var(--brand);
  color: var(--brand);
  background: var(--brand-soft);
}

.filter-tip {
  margin-top: auto;
  padding-top: 16px;
  border-top: 1px dashed var(--line);
}

.filter-tip p {
  margin-top: 10px;
  font-size: 11px;
  line-height: 1.8;
  color: var(--ink-3);
}

.results {
  min-width: 0;
}

.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
}

.toolbar-left {
  display: flex;
  gap: 8px;
}

.toolbar-search {
  width: 240px;
  height: 38px;
  padding: 0 14px;
  border-radius: 999px;
  border: 1px solid var(--line);
  background: rgba(255, 255, 255, 0.04);
  color: var(--ink);
  font-size: 12px;
  outline: none;
  transition: border-color 0.2s ease, background 0.2s ease;
}

.toolbar-search::placeholder {
  color: var(--ink-4);
}

.toolbar-search:focus {
  border-color: rgba(169, 210, 255, 0.6);
  background: rgba(255, 255, 255, 0.06);
}

.grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 18px;
}

.card-skeleton {
  height: 340px;
  border-radius: var(--radius);
}

@media (max-width: 1080px) {
  .grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 860px) {
  .list-layout {
    grid-template-columns: 1fr;
  }

  .filters {
    position: static;
    flex-direction: row;
    flex-wrap: wrap;
    gap: 16px;
  }

  .filter-block {
    flex: 1;
    min-width: 160px;
  }
}

@media (max-width: 560px) {
  .grid {
    grid-template-columns: 1fr 1fr;
    gap: 12px;
  }

  .toolbar-search {
    width: 100%;
  }

  .toolbar {
    flex-direction: column;
    align-items: stretch;
  }
}
</style>
