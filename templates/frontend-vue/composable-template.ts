/**
 * Vue 3 Composable 模板 (TypeScript)
 *
 * 使用说明：
 * 1. 复制此模板到 src/composables/ 或 src/hooks/ 目录
 * 2. 将 useEntityName 替换为实际名称（以 use 开头）
 * 3. 实现组合式逻辑
 * 4. 返回响应式状态和方法
 *
 * 命名规范: use + 功能名 (如 usePermission, usePagination)
 */

import { ref, computed, onMounted, onUnmounted } from 'vue'

interface UseEntityNameOptions {
  /** 自动加载 */
  immediate?: boolean
  /** 默认页大小 */
  pageSize?: number
}

export function useEntityName(options: UseEntityNameOptions = {}) {
  const { immediate = true, pageSize = 10 } = options

  // ===== 响应式状态 =====
  const loading = ref(false)
  const data = ref<unknown[]>([])
  const total = ref(0)
  const currentPage = ref(1)
  const keyword = ref('')

  // ===== 计算属性 =====
  const isEmpty = computed(() => data.value.length === 0)
  const totalPages = computed(() => Math.ceil(total.value / pageSize))

  // ===== 方法 =====
  async function fetchData() {
    loading.value = true
    try {
      // const result = await EntityNameService.list(currentPage.value, pageSize, keyword.value)
      // data.value = result.items
      // total.value = result.total
    } catch (error) {
      console.error('fetchData failed:', error)
    } finally {
      loading.value = false
    }
  }

  function refresh() {
    fetchData()
  }

  function reset() {
    data.value = []
    total.value = 0
    currentPage.value = 1
    keyword.value = ''
  }

  // ===== 生命周期 =====
  if (immediate) {
    onMounted(() => fetchData())
  }

  onUnmounted(() => reset())

  // ===== 返回 =====
  return {
    loading,
    data,
    total,
    currentPage,
    keyword,
    isEmpty,
    totalPages,
    fetchData,
    refresh,
    reset,
  }
}
