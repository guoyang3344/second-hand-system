<template>
  <div class="product-add-container">
    <el-card>
      <template #header>
        <span>发布商品</span>
      </template>

      <el-form
        ref="productFormRef"
        :model="productForm"
        :rules="rules"
        label-width="120px"
        class="product-form"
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
                :min="1"
                :step="1"
                style="width: 100%"
                placeholder="请输入库存数量"
              />
            </el-form-item>
          </el-col>
        </el-row>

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
          <el-button type="primary" :loading="loading" @click="handleSubmit">
            <el-icon><Check /></el-icon>
            发布商品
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
import { ref, reactive, watch } from 'vue'
import { useRouter } from 'vue-router'
import { publishProduct } from '@/api/product'
import { ElMessage } from 'element-plus'

const router = useRouter()

const productFormRef = ref(null)
const loading = ref(false)
const imageList = ref([''])

const productForm = reactive({
  name: '',
  description: '',
  price: undefined,
  originalPrice: undefined,
  category: '',
  stock: 1,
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
      loading.value = true
      try {
        productForm.images = imageList.value.filter(img => img).join(',')
        await publishProduct(productForm)
        ElMessage.success('商品发布成功')
        router.push('/admin/dashboard/product')
      } catch (error) {
        console.error('发布商品失败:', error)
      } finally {
        loading.value = false
      }
    }
  })
}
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
