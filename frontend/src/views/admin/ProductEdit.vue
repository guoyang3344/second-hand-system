<template>
  <div class="product-edit-container">
    <el-card>
      <template #header>
        <span>编辑商品</span>
      </template>

      <el-form
        ref="productFormRef"
        :model="productForm"
        :rules="rules"
        label-width="120px"
        class="product-form"
        v-loading="loading"
      >
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="productForm.name" placeholder="请输入商品名称" />
        </el-form-item>

        <el-form-item label="商品描述" prop="description">
          <el-input
            v-model="productForm.description"
            type="textarea"
            :rows="4"
            placeholder="请输入商品描述"
          />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="商品价格" prop="price">
              <el-input-number
                v-model="productForm.price"
                :precision="2"
                :min="0"
                :step="0.01"
                style="width: 100%"
                placeholder="请输入商品价格"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="原价" prop="originalPrice">
              <el-input-number
                v-model="productForm.originalPrice"
                :precision="2"
                :min="0"
                :step="0.01"
                style="width: 100%"
                placeholder="请输入原价（选填）"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="商品分类" prop="category">
              <el-select v-model="productForm.category" placeholder="请选择商品分类" style="width: 100%">
                <el-option label="手机数码" value="手机数码" />
                <el-option label="电脑办公" value="电脑办公" />
                <el-option label="家用电器" value="家用电器" />
                <el-option label="游戏设备" value="游戏设备" />
                <el-option label="图书文具" value="图书文具" />
                <el-option label="运动户外" value="运动户外" />
                <el-option label="其他" value="其他" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="库存" prop="stock">
              <el-input-number
                v-model="productForm.stock"
                :min="0"
                :step="1"
                style="width: 100%"
                placeholder="请输入库存数量"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="商品状态">
          <el-radio-group v-model="productForm.status">
            <el-radio :value="1">上架</el-radio>
            <el-radio :value="0">下架</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="商品图片" prop="images">
          <div class="image-inputs">
            <div v-for="(image, index) in imageList" :key="index" class="image-item">
              <el-input
                v-model="imageList[index]"
                placeholder="请输入图片URL"
                @blur="updateImages"
              />
              <el-button type="danger" icon="Delete" circle @click="removeImage(index)" />
            </div>
            <el-button type="primary" icon="Plus" @click="addImage">
              添加图片
            </el-button>
          </div>
          <div class="image-preview" v-if="imageList.length > 0 && imageList[0]">
            <el-image
              :src="imageList[0]"
              fit="cover"
              style="width: 200px; height: 200px; border-radius: 8px"
              :preview-src-list="imageList.filter(img => img)"
            />
            <span class="preview-tip">主图预览（第一张图片）</span>
          </div>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
            <el-icon><Check /></el-icon>
            保存修改
          </el-button>
          <el-button @click="$router.push('/admin/dashboard/product')">
            取消
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getProductDetail, updateProduct } from '@/api/product'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()

const productFormRef = ref(null)
const loading = ref(false)
const submitLoading = ref(false)
const imageList = ref([''])

const productForm = reactive({
  name: '',
  description: '',
  price: undefined,
  originalPrice: undefined,
  category: '',
  stock: 1,
  status: 1,
  images: ''
})

const rules = {
  name: [
    { required: true, message: '请输入商品名称', trigger: 'blur' },
    { max: 100, message: '商品名称长度不能超过100个字符', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入商品描述', trigger: 'blur' }
  ],
  price: [
    { required: true, message: '请输入商品价格', trigger: 'blur' }
  ],
  category: [
    { required: true, message: '请选择商品分类', trigger: 'change' }
  ],
  stock: [
    { required: true, message: '请输入库存数量', trigger: 'blur' }
  ]
}

const loadProduct = async () => {
  const id = route.params.id
  if (!id) return

  loading.value = true
  try {
    const res = await getProductDetail(id)
    const product = res.data
    
    productForm.name = product.name || ''
    productForm.description = product.description || ''
    productForm.price = product.price
    productForm.originalPrice = product.originalPrice
    productForm.category = product.category || ''
    productForm.stock = product.stock
    productForm.status = product.status
    productForm.images = product.images || ''
    
    if (product.images) {
      imageList.value = product.images.split(',')
    } else {
      imageList.value = ['']
    }
  } catch (error) {
    console.error('加载商品信息失败:', error)
    ElMessage.error('商品不存在或已被删除')
  } finally {
    loading.value = false
  }
}

const updateImages = () => {
  productForm.images = imageList.value.filter(img => img).join(',')
}

const addImage = () => {
  imageList.value.push('')
}

const removeImage = (index) => {
  imageList.value.splice(index, 1)
  updateImages()
}

const handleSubmit = async () => {
  if (!productFormRef.value) return

  await productFormRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        productForm.images = imageList.value.filter(img => img).join(',')
        await updateProduct(route.params.id, productForm)
        ElMessage.success('商品更新成功')
        router.push('/admin/dashboard/product')
      } catch (error) {
        console.error('更新商品失败:', error)
      } finally {
        submitLoading.value = false
      }
    }
  })
}

onMounted(() => {
  loadProduct()
})
</script>

<style scoped>
.product-form {
  max-width: 800px;
}

.image-inputs {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 15px;
}

.image-item {
  display: flex;
  gap: 10px;
  align-items: center;
}

.image-item .el-input {
  flex: 1;
}

.image-preview {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 10px;
}

.preview-tip {
  font-size: 12px;
  color: #999;
}
</style>
