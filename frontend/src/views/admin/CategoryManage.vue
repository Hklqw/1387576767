<template>
  <div>
    <a-card :bordered="false" class="card-container">
      <div class="table-page-search-wrapper">
        <a-form layout="inline">
          <a-row :gutter="48">
            <a-col :md="8" :sm="24">
              <a-button type="primary" @click="handleAdd">新建分类</a-button>
            </a-col>
          </a-row>
        </a-form>
      </div>

      <a-table
        :columns="columns"
        :data-source="categories"
        :loading="loading"
        rowKey="id"
        style="margin-top: 24px"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'action'">
            <span>
              <a @click="handleEdit(record)">编辑</a>
              <a-divider type="vertical" />
              <a @click="handleDelete(record.id)" style="color: #ff4d4f">删除</a>
            </span>
          </template>
        </template>
      </a-table>

      <a-modal
        v-model:visible="visible"
        :title="modalTitle"
        @ok="handleOk"
        @cancel="handleCancel"
      >
        <a-form :model="formState" :label-col="{ span: 5 }" :wrapper-col="{ span: 16 }">
          <a-form-item label="分类名称" required>
            <a-input v-model:value="formState.name" />
          </a-form-item>
          <a-form-item label="描述">
            <a-textarea v-model:value="formState.description" />
          </a-form-item>
        </a-form>
      </a-modal>
    </a-card>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue';
import { message, Modal } from 'ant-design-vue';
import { getCategories, createCategory, updateCategory, deleteCategory } from '@/services/category';

const loading = ref(false);
const categories = ref([]);
const visible = ref(false);
const modalTitle = ref('新建分类');
const formState = reactive({
  id: null,
  name: '',
  description: ''
});

const columns = [
  {
    title: 'ID',
    dataIndex: 'id',
    key: 'id',
  },
  {
    title: '分类名称',
    dataIndex: 'name',
    key: 'name',
  },
  {
    title: '描述',
    dataIndex: 'description',
    key: 'description',
  },
  {
    title: '操作',
    key: 'action',
  },
];

const fetchCategories = async () => {
  loading.value = true;
  try {
    const res = await getCategories();
    categories.value = res.data;
  } catch (error) {
    message.error('获取分类失败');
  } finally {
    loading.value = false;
  }
};

const handleAdd = () => {
  modalTitle.value = '新建分类';
  formState.id = null;
  formState.name = '';
  formState.description = '';
  visible.value = true;
};

const handleEdit = (record) => {
  modalTitle.value = '编辑分类';
  formState.id = record.id;
  formState.name = record.name;
  formState.description = record.description;
  visible.value = true;
};

const handleDelete = (id) => {
  Modal.confirm({
    title: '确认删除',
    content: '确定要删除这个分类吗？',
    onOk: async () => {
      try {
        await deleteCategory(id);
        message.success('删除成功');
        fetchCategories();
      } catch (error) {
        message.error('删除失败');
      }
    }
  });
};

const handleOk = async () => {
  if (!formState.name) {
    message.warning('请输入分类名称');
    return;
  }
  try {
    if (formState.id) {
      await updateCategory(formState.id, formState);
      message.success('更新成功');
    } else {
      await createCategory(formState);
      message.success('创建成功');
    }
    visible.value = false;
    fetchCategories();
  } catch (error) {
    message.error('操作失败');
  }
};

const handleCancel = () => {
  visible.value = false;
};

onMounted(() => {
  fetchCategories();
});
</script>
