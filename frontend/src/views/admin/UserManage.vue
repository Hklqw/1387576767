<template>
  <div>
    <a-card :bordered="false">
      <a-table
        :columns="columns"
        :data-source="users"
        :loading="loading"
        :pagination="pagination"
        @change="handleTableChange"
        rowKey="id"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'role'">
            <a-tag :color="record.role === 'ADMIN' ? 'red' : 'blue'">
              {{ record.role === 'ADMIN' ? '管理员' : '普通用户' }}
            </a-tag>
          </template>
          <template v-if="column.key === 'action'">
            <a @click="handleEdit(record)">编辑</a>
            <a-divider type="vertical" />
            <a-popconfirm title="确定删除此用户吗?" @confirm="handleDelete(record.id)">
               <a style="color: #ff4d4f">删除</a>
            </a-popconfirm>
          </template>
        </template>
      </a-table>

      <a-modal
        v-model:visible="visible"
        title="编辑用户"
        @ok="handleOk"
      >
        <a-form :model="formState" :label-col="{ span: 5 }" :wrapper-col="{ span: 16 }">
            <a-form-item label="用户名">
                <a-input v-model:value="formState.username" disabled />
            </a-form-item>
            <a-form-item label="角色">
                <a-select v-model:value="formState.role">
                    <a-select-option value="USER">普通用户</a-select-option>
                    <a-select-option value="ADMIN">管理员</a-select-option>
                </a-select>
            </a-form-item>
        </a-form>
      </a-modal>
    </a-card>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue';
import { message } from 'ant-design-vue';
import request from '@/utils/request';

const loading = ref(false);
const users = ref([]);
const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
});
const visible = ref(false);
const formState = reactive({
    id: null,
    username: '',
    role: 'USER'
});

const columns = [
  {
    title: 'ID',
    dataIndex: 'id',
    key: 'id',
  },
  {
    title: '用户名',
    dataIndex: 'username',
    key: 'username',
  },
  {
    title: '角色',
    dataIndex: 'role',
    key: 'role',
  },
  {
    title: '注册时间',
    dataIndex: 'createdAt',
    key: 'createdAt',
  },
  {
    title: '操作',
    key: 'action',
  },
];

const fetchUsers = async () => {
  loading.value = true;
  try {
    const res = await request.get('/users', {
        params: {
            page: pagination.current - 1,
            size: pagination.pageSize
        }
    });
    if (res.code === 200) {
        users.value = res.data.content;
        pagination.total = res.data.totalElements;
    }
  } catch (error) {
    message.error('获取用户列表失败');
  } finally {
    loading.value = false;
  }
};

const handleTableChange = (pag) => {
  pagination.current = pag.current;
  pagination.pageSize = pag.pageSize;
  fetchUsers();
};

const handleEdit = (record) => {
    formState.id = record.id;
    formState.username = record.username;
    formState.role = record.role;
    visible.value = true;
};

const handleDelete = async (id) => {
    try {
        await request.delete(`/users/${id}`);
        message.success('删除成功');
        fetchUsers();
    } catch (error) {
        message.error('删除失败');
    }
};

const handleOk = async () => {
    try {
        await request.put(`/users/${formState.id}`, {
            role: formState.role
        });
        message.success('更新成功');
        visible.value = false;
        fetchUsers();
    } catch (error) {
        message.error('更新失败');
    }
};

onMounted(() => {
  fetchUsers();
});
</script>
