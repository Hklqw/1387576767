<template>
  <div class="category-list">
    <div class="page-header">
      <h2>分类管理</h2>
      <a-button type="primary" @click="showModal()">
        <PlusOutlined /> 新增分类
      </a-button>
    </div>
    
    <a-table
      :columns="columns"
      :data-source="categories"
      :loading="loading"
      row-key="id"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'action'">
          <a-space>
            <a-button type="link" size="small" @click="showModal(record)">
              编辑
            </a-button>
            <a-popconfirm
              title="确定要删除这个分类吗？"
              @confirm="handleDelete(record.id)"
            >
              <a-button type="link" danger size="small">删除</a-button>
            </a-popconfirm>
          </a-space>
        </template>
        
        <template v-if="column.key === 'createdAt'">
          {{ formatDate(record.createdAt) }}
        </template>
      </template>
    </a-table>
    
    <!-- Category Modal -->
    <a-modal
      v-model:open="modalVisible"
      :title="editingCategory ? '编辑分类' : '新增分类'"
      @ok="handleSubmit"
      :confirm-loading="submitting"
    >
      <a-form :model="formState" :rules="rules" ref="formRef" layout="vertical">
        <a-form-item label="分类名称" name="name">
          <a-input v-model:value="formState.name" placeholder="请输入分类名称" />
        </a-form-item>
        
        <a-form-item label="分类描述" name="description">
          <a-textarea
            v-model:value="formState.description"
            placeholder="请输入分类描述"
            :rows="4"
          />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { getCategories, createCategory, updateCategory, deleteCategory } from '@/services/category'
import { PlusOutlined } from '@ant-design/icons-vue'
import dayjs from 'dayjs'

const loading = ref(false)
const categories = ref([])
const modalVisible = ref(false)
const submitting = ref(false)
const editingCategory = ref(null)
const formRef = ref(null)

const formState = reactive({
  name: '',
  description: ''
})

const rules = {
  name: [{ required: true, message: '请输入分类名称' }]
}

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 80 },
  { title: '分类名称', dataIndex: 'name', key: 'name' },
  { title: '分类描述', dataIndex: 'description', key: 'description' },
  { title: '创建时间', key: 'createdAt', width: 180 },
  { title: '操作', key: 'action', width: 150 }
]

function formatDate(date) {
  return date ? dayjs(date).format('YYYY-MM-DD HH:mm') : '-'
}

async function loadCategories() {
  loading.value = true
  try {
    const res = await getCategories()
    categories.value = res.data
  } catch (error) {
    console.error('Failed to load categories:', error)
  } finally {
    loading.value = false
  }
}

function showModal(category = null) {
  editingCategory.value = category
  if (category) {
    formState.name = category.name
    formState.description = category.description || ''
  } else {
    formState.name = ''
    formState.description = ''
  }
  modalVisible.value = true
}

async function handleSubmit() {
  try {
    await formRef.value.validate()
    
    submitting.value = true
    
    if (editingCategory.value) {
      await updateCategory(editingCategory.value.id, formState)
      message.success('分类更新成功')
    } else {
      await createCategory(formState)
      message.success('分类创建成功')
    }
    
    modalVisible.value = false
    loadCategories()
  } catch (error) {
    console.error('Failed to save category:', error)
  } finally {
    submitting.value = false
  }
}

async function handleDelete(id) {
  try {
    await deleteCategory(id)
    message.success('删除成功')
    loadCategories()
  } catch (error) {
    console.error('Failed to delete category:', error)
  }
}

onMounted(() => {
  loadCategories()
})
</script>

<style scoped>
.category-list {
  padding: 0;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.page-header h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
}
</style>
