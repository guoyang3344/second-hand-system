<template>
  <div class="detail-container">
    <el-header class="header">
      <div class="logo" @click="$router.push('/home')">
        <el-icon><ShoppingCart /></el-icon>
        <span>二手拍卖系统</span>
      </div>
      <div class="nav-right">
        <el-button text @click="$router.push('/home')">
          <el-icon><HomeFilled /></el-icon>
          返回首页
        </el-button>
      </div>
    </el-header>

    <el-main class="main">
      <el-card v-loading="loading" class="product-detail-card">
        <div v-if="product.id" class="product-detail">
          <div class="product-images">
            <div class="main-image">
              <img :src="currentImage" alt="" />
            </div>
            <div class="thumbnails" v-if="imageList.length > 1">
              <div
                v-for="(img, index) in imageList"
                :key="index"
                class="thumbnail"
                :class="{ active: currentImageIndex === index }"
                @click="currentImageIndex = index"
              >
                <img :src="img" alt="" />
              </div>
            </div>
          </div>

          <div class="product-info">
            <h1 class="product-name">{{ product.name }}</h1>
            <div class="product-price">
              <span class="current-price">¥{{ product.price }}</span>
              <span class="original-price" v-if="product.originalPrice">¥{{ product.originalPrice }}</span>
              <span class="discount" v-if="product.originalPrice">
                {{ ((1 - product.price / product.originalPrice) * 100).toFixed(0) }}% OFF
              </span>
            </div>

            <div class="product-meta">
              <div class="meta-item">
                <span class="label">库存：</span>
                <span class="value">{{ product.stock }} 件</span>
              </div>
              <div class="meta-item">
                <span class="label">浏览：</span>
                <span class="value">{{ product.viewCount }} 次</span>
              </div>
              <div class="meta-item">
                <span class="label">分类：</span>
                <span class="value">{{ product.category || '未分类' }}</span>
              </div>
              <div class="meta-item">
                <span class="label">发布时间：</span>
                <span class="value">{{ formatTime(product.createTime) }}</span>
              </div>
            </div>

            <div class="purchase-section">
              <div class="quantity-section">
                <span class="label">购买数量：</span>
                <el-input-number
                  v-model="quantity"
                  :min="1"
                  :max="product.stock"
                  size="large"
                />
              </div>

              <div class="action-buttons">
                <el-button
                  type="primary"
                  size="large"
                  :loading="buyLoading"
                  @click="handleBuy"
                  :disabled="product.stock <= 0"
                >
                  <el-icon><ShoppingCart /></el-icon>
                  立即购买
                </el-button>
                <el-button
                  type="info"
                  size="large"
                  @click="goBack"
                >
                  <el-icon><Back /></el-icon>
                  返回
                </el-button>
              </div>
            </div>
          </div>
        </div>

        <el-empty v-else description="商品不存在或已下架" />
      </el-card>

      <el-card v-if="product.description" class="description-card">
        <template #header>
          <span>商品描述</span>
        </template>
        <div class="description-content">
          <p>{{ product.description }}</p>
        </div>
      </el-card>
    </el-main>

    <el-dialog
      v-model="orderDialogVisible"
      title="确认订单"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form :model="orderForm" label-width="100px">
        <el-form-item label="商品名称">
          <span>{{ product.name }}</span>
        </el-form-item>
        <el-form-item label="商品价格">
          <span class="price-text">¥{{ product.price }}</span>
        </el-form-item>
        <el-form-item label="购买数量">
          <span>{{ quantity }} 件</span>
        </el-form-item>
        <el-form-item label="总金额">
          <span class="price-text total-price">¥{{ (product.price * quantity).toFixed(2) }}</span>
        </el-form-item>
        <el-form-item label="收货人" required>
          <el-input v-model="orderForm.receiverName" placeholder="请输入收货人姓名" />
        </el-form-item>
        <el-form-item label="联系电话" required>
          <el-input v-model="orderForm.receiverPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="收货地址" required>
          <el-input
            v-model="orderForm.receiverAddress"
            type="textarea"
            :rows="3"
            placeholder="请输入详细收货地址"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="orderForm.remark"
            type="textarea"
            :rows="2"
            placeholder="选填，可以写下您的特殊要求"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="orderDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmitOrder">
          确认下单
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getProductDetail } from '@/api/product'
import { createOrder } from '@/api/order'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const buyLoading = ref(false)
const submitLoading = ref(false)
const currentImageIndex = ref(0)
const quantity = ref(1)
const orderDialogVisible = ref(false)

const product = ref({})

const orderForm = ref({
  receiverName: '',
  receiverPhone: '',
  receiverAddress: '',
  remark: ''
})

const imageList = computed(() => {
  if (!product.value.images) return []
  return product.value.images.split(',').filter(img => img.trim())
})

const currentImage = computed(() => {
  if (imageList.value.length > 0) {
    return imageList.value[currentImageIndex.value]
  }
  return 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=product%20placeholder%20image%20gray%20background&image_size=square'
})

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString()
}

const loadProduct = async () => {
  const id = route.params.id
  if (!id) return
  
  loading.value = true
  try {
    const res = await getProductDetail(id)
    product.value = res.data
  } catch (error) {
    console.error('加载商品失败:', error)
    ElMessage.error('商品不存在或已下架')
  } finally {
    loading.value = false
  }
}

const handleBuy = () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  if (product.value.stock < quantity.value) {
    ElMessage.error('库存不足')
    return
  }

  orderDialogVisible.value = true
}

const handleSubmitOrder = async () => {
  if (!orderForm.value.receiverName) {
    ElMessage.warning('请输入收货人姓名')
    return
  }
  if (!orderForm.value.receiverPhone) {
    ElMessage.warning('请输入联系电话')
    return
  }
  if (!orderForm.value.receiverAddress) {
    ElMessage.warning('请输入收货地址')
    return
  }

  submitLoading.value = true
  try {
    const orderData = {
      productId: product.value.id,
      quantity: quantity.value,
      receiverName: orderForm.value.receiverName,
      receiverPhone: orderForm.value.receiverPhone,
      receiverAddress: orderForm.value.receiverAddress,
      remark: orderForm.value.remark
    }

    const res = await createOrder(orderData)
    orderDialogVisible.value = false
    ElMessage.success('下单成功')
    
    ElMessageBox.confirm('下单成功！是否前往订单页面？', '提示', {
      confirmButtonText: '前往订单',
      cancelButtonText: '留在当前页',
      type: 'success'
    }).then(() => {
      router.push('/order')
    }).catch(() => {})
  } catch (error) {
    console.error('下单失败:', error)
  } finally {
    submitLoading.value = false
  }
}

const goBack = () => {
  router.back()
}

watch(
  () => route.params.id,
  () => {
    loadProduct()
    currentImageIndex.value = 0
    quantity.value = 1
  }
)

onMounted(() => {
  loadProduct()
})
</script>

<style scoped>
.detail-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f5f5f5;
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 0 50px;
  color: white;
  height: 70px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 20px;
  font-weight: bold;
  cursor: pointer;
}

.nav-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.nav-right .el-button {
  color: white;
}

.main {
  flex: 1;
  padding: 20px 50px;
}

.product-detail-card {
  margin-bottom: 20px;
}

.product-detail {
  display: flex;
  gap: 40px;
}

.product-images {
  flex-shrink: 0;
}

.main-image {
  width: 400px;
  height: 400px;
  border: 1px solid #eee;
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 15px;
}

.main-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.thumbnails {
  display: flex;
  gap: 10px;
}

.thumbnail {
  width: 60px;
  height: 60px;
  border: 2px solid transparent;
  border-radius: 4px;
  overflow: hidden;
  cursor: pointer;
}

.thumbnail.active {
  border-color: #409eff;
}

.thumbnail img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-info {
  flex: 1;
}

.product-name {
  font-size: 24px;
  color: #333;
  margin: 0 0 20px 0;
}

.product-price {
  background: #fff5f5;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
  display: flex;
  align-items: baseline;
  gap: 15px;
}

.current-price {
  font-size: 32px;
  font-weight: bold;
  color: #e64340;
}

.original-price {
  font-size: 16px;
  color: #999;
  text-decoration: line-through;
}

.discount {
  background: #e64340;
  color: white;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 14px;
}

.product-meta {
  margin-bottom: 30px;
}

.meta-item {
  display: flex;
  margin-bottom: 12px;
  font-size: 14px;
}

.meta-item .label {
  color: #999;
  width: 80px;
}

.meta-item .value {
  color: #333;
}

.purchase-section {
  border-top: 1px solid #eee;
  padding-top: 20px;
}

.quantity-section {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}

.quantity-section .label {
  color: #999;
  margin-right: 15px;
}

.action-buttons {
  display: flex;
  gap: 15px;
}

.action-buttons .el-button {
  padding: 15px 40px;
}

.description-card {
  margin-bottom: 20px;
}

.description-card :deep(.el-card__header) {
  font-weight: bold;
  font-size: 16px;
}

.description-content {
  font-size: 14px;
  line-height: 1.8;
  color: #666;
}

.price-text {
  color: #e64340;
  font-weight: bold;
}

.total-price {
  font-size: 18px;
}
</style>
