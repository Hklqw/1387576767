<template>
  <div class="product-form">
    <div class="page-header">
      <h2>{{ isEdit ? '编辑商品' : '新增商品' }}</h2>
    </div>
    
    <a-card :loading="loading">
      <a-form
        :model="formState"
        :rules="rules"
        :label-col="{ span: 4 }"
        :wrapper-col="{ span: 16 }"
        @finish="handleSubmit"
      >
        <a-form-item label="商品名称" name="name">
          <a-input v-model:value="formState.name" placeholder="请输入商品名称" />
        </a-form-item>
        
        <a-form-item label="商品分类" name="categoryId">
          <a-select v-model:value="formState.categoryId" placeholder="请选择分类" allow-clear>
            <a-select-option v-for="cat in categories" :key="cat.id" :value="cat.id">
              {{ cat.name }}
            </a-select-option>
          </a-select>
        </a-form-item>
        
        <a-form-item label="商品价格" name="price">
          <a-input-number
            v-model:value="formState.price"
            :min="0.01"
            :precision="2"
            style="width: 200px"
            placeholder="请输入价格"
          >
            <template #prefix>¥</template>
          </a-input-number>
        </a-form-item>
        
        <a-form-item label="库存数量" name="stock">
          <a-input-number
            v-model:value="formState.stock"
            :min="0"
            style="width: 200px"
            placeholder="请输入库存"
          />
        </a-form-item>
        
        <a-form-item label="商品图片" name="imageUrl">
          <a-upload
            :file-list="fileList"
            :before-upload="beforeUpload"
            :custom-request="handleUpload"
            list-type="picture-card"
            :max-count="1"
            accept="image/*"
            @remove="handleRemove"
          >
            <div v-if="fileList.length < 1">
              <plus-outlined />
              <div style="margin-top: 8px">上传图片</div>
            </div>
          </a-upload>
          <div v-if="formState.imageUrl && fileList.length === 0" class="image-preview">
            <a-image :src="getFullImageUrl(formState.imageUrl)" :width="120" />
            <a-button size="small" danger @click="formState.imageUrl = ''">移除</a-button>
          </div>
        </a-form-item>
        
        <a-form-item label="商品状态" name="status">
          <a-radio-group v-model:value="formState.status">
            <a-radio :value="1">上架</a-radio>
            <a-radio :value="0">下架</a-radio>
          </a-radio-group>
        </a-form-item>
        
        <a-form-item label="商品描述" name="description">
          <a-textarea
            v-model:value="formState.description"
            placeholder="请输入商品描述"
            :rows="4"
          />
        </a-form-item>
        
        <a-form-item :wrapper-col="{ offset: 4, span: 16 }">
          <a-space>
            <a-button type="primary" html-type="submit" :loading="submitting">
              {{ isEdit ? '保存修改' : '创建商品' }}
            </a-button>
            <a-button @click="$router.back()">取消</a-button>
          </a-space>
        </a-form-item>
      </a-form>
    </a-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { PlusOutlined } from '@ant-design/icons-vue'
import { getProductById, createProduct, updateProduct } from '@/services/product'
import { getCategories } from '@/services/category'
import { uploadImage } from '@/services/upload'

const route = useRoute()
const router = useRouter()

const productId = computed(() => route.params.id)
const isEdit = computed(() => !!productId.value)

const loading = ref(false)
const submitting = ref(false)
const categories = ref([])
const fileList = ref([])
const uploading = ref(false)

const formState = reactive({
  name: '',
  categoryId: undefined,
  price: undefined,
  stock: 0,
  imageUrl: '',
  status: 1,
  description: ''
})

const rules = {
  name: [{ required: true, message: '请输入商品名称' }],
  price: [{ required: true, message: '请输入商品价格' }],
  stock: [{ required: true, message: '请输入库存数量' }]
}

async function loadCategories() {
  try {
    const res = await getCategories()
    categories.value = res.data
  } catch (error) {
    console.error('Failed to load categories:', error)
  }
}

function beforeUpload(file) {
  const isImage = file.type.startsWith('image/')
  if (!isImage) {
    message.error('只能上传图片文件!')
    return false
  }
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isLt5M) {
    message.error('图片大小不能超过 5MB!')
    return false
  }
  return true
}

async function handleUpload({ file, onSuccess, onError }) {
  uploading.value = true
  try {
    const res = await uploadImage(file)
    if (res.code === 200) {
      formState.imageUrl = res.data
      fileList.value = [{
        uid: '-1',
        name: file.name,
        status: 'done',
        url: getFullImageUrl(res.data)
      }]
      onSuccess(res.data)
      message.success('上传成功')
    } else {
      onError(new Error(res.message))
      message.error('上传失败: ' + res.message)
    }
  } catch (error) {
    onError(error)
    message.error('上传失败')
  } finally {
    uploading.value = false
  }
}

function handleRemove() {
  fileList.value = []
  formState.imageUrl = ''
}

function getFullImageUrl(url) {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return 'http://localhost:8080' + url
}

async function loadProduct() {
  if (!isEdit.value) return
  
  loading.value = true
  try {
    const res = await getProductById(productId.value)
    const product = res.data
    
    formState.name = product.name
    formState.categoryId = product.categoryId
    formState.price = product.price
    formState.stock = product.stock
    formState.imageUrl = product.imageUrl
    formState.status = product.status
    formState.description = product.description
  } catch (error) {
    console.error('Failed to load product:', error)
    message.error('加载商品信息失败')
  } finally {
    loading.value = false
  }
}

async function handleSubmit() {
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateProduct(productId.value, formState)
      message.success('商品更新成功')
    } else {
      await createProduct(formState)
      message.success('商品创建成功')
    }
    router.push('/products')
  } catch (error) {
    console.error('Failed to save product:', error)
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadCategories()
  loadProduct()
})
</script>

<style scoped>
.product-form {
  padding: 0;
}

.page-header {
  margin-bottom: 24px;
}

.page-header h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
}

.image-preview {
  margin-top: 8px;
}
</style>
