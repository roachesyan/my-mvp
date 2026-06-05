<!--
  Vue 3 页面模板 (Composition API + TypeScript + Ant Design Vue)

  使用说明：
  1. 复制此模板到 src/views/ 或 src/pages/ 对应模块目录
  2. 将 PageName 替换为实际页面名
  3. 在 types/ 中定义类型
  4. 在 api/ 或 services/ 中定义 API 调用
  5. 在 router/ 中注册路由
-->

<template>
  <div class="page-name-container">
    <!-- 搜索栏 -->
    <a-space class="search-bar" :size="12">
      <a-input-search
        v-model:value="keyword"
        placeholder="搜索关键词"
        style="width: 300px"
        allow-clear
        @search="handleSearch"
      />
      <a-button type="primary" @click="handleCreate">
        <template #icon>
          <PlusOutlined />
        </template>
        新增
      </a-button>
    </a-space>

    <!-- 数据表格 -->
    <a-table
      :columns="columns"
      :data-source="tableData"
      :loading="loading"
      :pagination="pagination"
      row-key="id"
      @change="handleTableChange"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.dataIndex === 'createdAt'">
          {{ formatDate(record.createdAt) }}
        </template>
        <template v-if="column.dataIndex === 'action'">
          <a-space :size="0">
            <a-button
              type="link"
              size="small"
              @click="handleEdit(record)"
            >
              编辑
            </a-button>
            <a-divider type="vertical" />
            <a-popconfirm
              title="确认删除？删除后不可恢复"
              @confirm="handleDelete(record.id)"
            >
              <a-button type="link" size="small" danger>删除</a-button>
            </a-popconfirm>
          </a-space>
        </template>
      </template>
    </a-table>

    <!-- 新增/编辑弹窗 -->
    <a-modal
      v-model:open="modalVisible"
      :title="editingItem ? '编辑' : '新增'"
      :confirm-loading="submitLoading"
      destroy-on-close
      @ok="handleSubmit"
      @cancel="handleCancel"
    >
      <a-form
        ref="formRef"
        :model="formModel"
        :rules="formRules"
        :label-col="{ span: 6 }"
        :wrapper-col="{ span: 16 }"
      >
        <!-- TODO: 根据业务添加表单项 -->
        <!--
        <a-form-item label="名称" name="name">
          <a-input v-model:value="formModel.name" placeholder="请输入名称" />
        </a-form-item>
        -->
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { message, type FormInstance, type TableProps } from 'ant-design-vue'
import { PlusOutlined } from '@ant-design/icons-vue'

// ===== 类型定义 =====
// 建议放到 types/ 目录下独立管理
interface PageNameItem {
  id: number
  name: string
  status: number
  createdAt: string
}

interface CreatePageNameDTO {
  name: string
}

interface UpdatePageNameDTO {
  name: string
}

interface PageResult<T> {
  items: T[]
  total: number
  page: number
  size: number
  totalPages: number
}

// ===== 服务层引用 =====
// import { PageNameService } from '@/api/pageName'

// ===== 状态定义 =====
const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref<PageNameItem[]>([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const keyword = ref('')
const modalVisible = ref(false)
const editingItem = ref<PageNameItem | null>(null)
const formRef = ref<FormInstance>()

const formModel = reactive<CreatePageNameDTO & UpdatePageNameDTO>({
  name: '',
})

const formRules = reactive({
  name: [
    { required: true, message: '请输入名称', trigger: 'blur' },
    { min: 2, max: 50, message: '长度 2-50 个字符', trigger: 'blur' },
  ],
})

// ===== 表格配置 =====
const columns = [
  { title: 'ID', dataIndex: 'id', width: 80 },
  // { title: '名称', dataIndex: 'name' },
  // { title: '状态', dataIndex: 'status', width: 100 },
  { title: '创建时间', dataIndex: 'createdAt', width: 180 },
  { title: '操作', dataIndex: 'action', width: 160, fixed: 'right' },
]

const pagination = computed(() => ({
  current: currentPage.value,
  pageSize: pageSize.value,
  total: total.value,
  showSizeChanger: true,
  showQuickJumper: true,
  showTotal: (t: number) => `共 ${t} 条`,
}))

// ===== 数据加载 =====
async function fetchData() {
  loading.value = true
  try {
    // const result = await PageNameService.list(currentPage.value, pageSize.value, keyword.value)
    // tableData.value = result.items
    // total.value = result.total
    console.log('fetchData:', currentPage.value, pageSize.value, keyword.value)
  } catch (error) {
    message.error('获取数据失败')
  } finally {
    loading.value = false
  }
}

// ===== 事件处理 =====
const handleTableChange: TableProps['onChange'] = (pag) => {
  currentPage.value = pag.current ?? 1
  pageSize.value = pag.pageSize ?? 10
  fetchData()
}

function handleSearch() {
  currentPage.value = 1
  fetchData()
}

function handleCreate() {
  editingItem.value = null
  formModel.name = ''
  modalVisible.value = true
}

function handleEdit(record: PageNameItem) {
  editingItem.value = record
  formModel.name = record.name
  modalVisible.value = true
}

async function handleSubmit() {
  try {
    await formRef.value?.validate()
    submitLoading.value = true

    if (editingItem.value) {
      // await PageNameService.update(editingItem.value.id, formModel as UpdatePageNameDTO)
      message.success('更新成功')
    } else {
      // await PageNameService.create(formModel as CreatePageNameDTO)
      message.success('创建成功')
    }

    modalVisible.value = false
    fetchData()
  } catch {
    // 表单校验失败，不提示
  } finally {
    submitLoading.value = false
  }
}

function handleCancel() {
  modalVisible.value = false
  formRef.value?.resetFields()
}

async function handleDelete(id: number) {
  try {
    // await PageNameService.delete(id)
    message.success('删除成功')
    fetchData()
  } catch {
    message.error('删除失败')
  }
}

// ===== 工具函数 =====
function formatDate(dateStr: string): string {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString('zh-CN')
}

// ===== 生命周期 =====
onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.page-name-container {
  padding: 24px;
}

.search-bar {
  margin-bottom: 16px;
}
</style>
