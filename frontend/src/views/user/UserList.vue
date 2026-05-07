<template>
  <div class="user-list">
    <div class="page-header">
      <h2>用户管理</h2>
    </div>
    
    <a-table
      :columns="columns"
      :data-source="users"
      :loading="loading"
      :pagination="pagination"
      @change="handleTableChange"
      row-key="id"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'role'">
          <a-tag :color="record.role === 'ADMIN' ? 'red' : 'blue'">
            {{ record.role === 'ADMIN' ? '管理员' : '普通用户' }}
          </a-tag>
        </template>
        
        <template v-if="column.key === 'createdAt'">
          {{ formatDate(record.createdAt) }}
        </template>
        
        <template v-if="column.key === 'action'">
          <a-space>
            <a-button type="link" size="small" @click="showModal(record)">
              编辑
            </a-button>
            <a-popconfirm
              title="确定要删除这个用户吗？"
              @confirm="handleDelete(record.id)"
            >
              <a-button type="link" danger size="small">删除</a-button>
            </a-popconfirm>
          </a-space>
        </template>
      </template>
    </a-table>
    
    <!-- Edit Modal -->
    <a-modal
      v-model:open="modalVisible"
      title="编辑用户"
      @ok="handleSubmit"
      :confirm-loading="submitting"
    >
      <a-form :model="formState" :rules="rules" ref="formRef" layout="vertical">
        <a-form-item label="用户名">
          <a-input :value="editingUser?.username" disabled />
        </a-form-item>
        
        <a-form-item label="邮箱" name="email">
          <a-input v-model:value="formState.email" placeholder="请输入邮箱" />
        </a-form-item>
        
        <a-form-item label="手机号" name="phone">
          <a-input v-model:value="formState.phone" placeholder="请输入手机号" />
        </a-form-item>
        
        <a-form-item label="角色" name="role">
          <a-select v-model:value="formState.role" placeholder="请选择角色">
            <a-select-option value="USER">普通用户</a-select-option>
            <a-select-option value="ADMIN">管理员</a-select-option>
          </a-select>
        </a-form-item>
        
        <a-form-item label="新密码" name="password">
          <a-input-password v-model:value="formState.password" placeholder="留空则不修改密码" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { getUsers, updateUser, deleteUser } from '@/services/user'
import dayjs from 'dayjs'

const loading = ref(false)
const users = ref([])
const modalVisible = ref(false)
const submitting = ref(false)
const editingUser = ref(null)
const formRef = ref(null)

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (total) => `共 ${total} 条`
})

const formState = reactive({
  email: '',
  phone: '',
  role: '',
  password: ''
})

const rules = {
  email: [{ type: 'email', message: '请输入有效的邮箱地址' }]
}

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 80 },
  { title: '用户名', dataIndex: 'username', key: 'username' },
  { title: '邮箱', dataIndex: 'email', key: 'email' },
  { title: '手机号', dataIndex: 'phone', key: 'phone' },
  { title: '角色', key: 'role', dataIndex: 'role' },
  { title: '创建时间', key: 'createdAt', width: 180 },
  { title: '操作', key: 'action', width: 150 }
]

function formatDate(date) {
  return date ? dayjs(date).format('YYYY-MM-DD HH:mm') : '-'
}

async function loadUsers() {
  loading.value = true
  try {
    const res = await getUsers({
      page: pagination.current - 1,
      size: pagination.pageSize
    })
    users.value = res.data.content
    pagination.total = res.data.totalElements
  } catch (error) {
    console.error('Failed to load users:', error)
  } finally {
    loading.value = false
  }
}

function handleTableChange(pag) {
  pagination.current = pag.current
  pagination.pageSize = pag.pageSize
  loadUsers()
}

function showModal(user) {
  editingUser.value = user
  formState.email = user.email || ''
  formState.phone = user.phone || ''
  formState.role = user.role
  formState.password = ''
  modalVisible.value = true
}

async function handleSubmit() {
  try {
    await formRef.value.validate()
    
    submitting.value = true
    
    const data = {
      email: formState.email || undefined,
      phone: formState.phone || undefined,
      role: formState.role,
      password: formState.password || undefined
    }
    
    await updateUser(editingUser.value.id, data)
    message.success('用户更新成功')
    modalVisible.value = false
    loadUsers()
  } catch (error) {
    console.error('Failed to update user:', error)
  } finally {
    submitting.value = false
  }
}

async function handleDelete(id) {
  try {
    await deleteUser(id)
    message.success('删除成功')
    loadUsers()
  } catch (error) {
    console.error('Failed to delete user:', error)
  }
}

onMounted(() => {
  loadUsers()
})
</script>

<style scoped>
.user-list {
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
