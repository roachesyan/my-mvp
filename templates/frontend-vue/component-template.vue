<!--
  Vue 3 组件模板 (Composition API + TypeScript)

  使用说明：
  1. 复制此模板到 src/components/ 对应目录
  2. 将 ComponentName 替换为实际组件名（多个单词，PascalCase）
  3. 在 types/ 中定义 Props 接口
  4. 实现组件逻辑
  5. 编写对应的测试文件

  命名规范：
  - 公用组件: 公司缩写 + 功能名 (如 GdcDatePicker)
  - 页面内部组件: 模块简写 + 功能 + Item (如 UserDetailItem)
-->

<template>
  <div :class="['component-name', className]">
    <!-- 组件内容 -->
    <slot />
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'

// ===== Props 定义 =====
interface Props {
  /** 自定义类名 */
  className?: string
  /** 组件描述 */
  title?: string
}

const props = withDefaults(defineProps<Props>(), {
  className: '',
  title: '',
})

// ===== Emits 定义 =====
interface Emits {
  (e: 'update', value: string): void
  (e: 'change', payload: { field: string; value: unknown }): void
}

const emit = defineEmits<Emits>()

// ===== 响应式状态 =====
// const internalValue = ref('')

// ===== 计算属性 =====
const displayTitle = computed(() => props.title || '默认标题')

// ===== 方法 =====
// function handleClick() {
//   emit('update', 'new value')
// }

// ===== 暴露给父组件的方法（如需要） =====
// defineExpose({
//   refresh,
//   reset,
// })
</script>

<style scoped>
.component-name {
  /* BEM 命名: .block__element--modifier */
}
</style>
