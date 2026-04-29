<template>
  <div class="detail-container">
    <header class="header">
      <div class="header-content">
        <button class="back-btn" @click="goBack">← 返回</button>
        <h1>商品详情</h1>
      </div>
    </header>

    <div class="detail-content" v-if="product">
      <div class="product-image-wrapper">
        <img :src="product.imageUrl || 'https://via.placeholder.com/400'" alt="商品图片" class="product-detail-image" />
      </div>
      <div class="product-detail-info">
        <h2 class="product-title">{{ product.name }}</h2>
        <p class="product-detail-price">¥{{ product.price }}</p>
        <p class="product-detail-desc">{{ product.description }}</p>
        <div class="product-meta">
          <span>状态：{{ product.status === 1 ? '在售' : '已售出' }}</span>
        </div>
        <button 
          v-if="product.status === 1" 
          class="buy-btn" 
          @click="handleBuy"
        >
          立即购买
        </button>
        <button 
          v-else 
          class="buy-btn disabled" 
          disabled
        >
          已售出
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { productAPI, orderAPI } from '../api'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()
const product = ref(null)

const loadProduct = async () => {
  try {
    const response = await productAPI.getById(route.params.id)
    if (response.code === 200) {
      product.value = response.data
    }
  } catch (error) {
    console.error('加载商品详情失败:', error)
  }
}

const goBack = () => {
  router.push('/home')
}

const handleBuy = async () => {
  const user = JSON.parse(localStorage.getItem('user'))
  try {
    const response = await orderAPI.create({
      userId: user.id,
      productId: product.value.id
    })
    if (response.code === 200) {
      alert('下单成功！')
      router.push('/orders')
    } else {
      alert(response.message)
    }
  } catch (error) {
    alert('下单失败，请重试')
  }
}

onMounted(() => {
  loadProduct()
})
</script>

<style scoped>
.detail-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 15px 20px;
  color: white;
}

.header-content {
  display: flex;
  align-items: center;
  gap: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.back-btn {
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: white;
  padding: 8px 16px;
  border-radius: 4px;
  cursor: pointer;
  transition: background 0.3s;
}

.back-btn:hover {
  background: rgba(255, 255, 255, 0.3);
}

.detail-content {
  max-width: 1200px;
  margin: 30px auto;
  padding: 0 20px;
  display: flex;
  gap: 40px;
  background: white;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 2px 15px rgba(0, 0, 0, 0.1);
}

.product-image-wrapper {
  flex: 1;
}

.product-detail-image {
  width: 100%;
  height: 400px;
  object-fit: cover;
}

.product-detail-info {
  flex: 1;
  padding: 30px;
}

.product-title {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 20px;
  color: #333;
}

.product-detail-price {
  font-size: 32px;
  font-weight: bold;
  color: #e74c3c;
  margin-bottom: 20px;
}

.product-detail-desc {
  font-size: 16px;
  color: #666;
  line-height: 1.8;
  margin-bottom: 20px;
}

.product-meta {
  margin-bottom: 30px;
  color: #888;
}

.buy-btn {
  width: 100%;
  padding: 15px;
  background: linear-gradient(135deg, #e74c3c 0%, #c0392b 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 18px;
  font-weight: bold;
  cursor: pointer;
  transition: opacity 0.3s;
}

.buy-btn:hover {
  opacity: 0.9;
}

.buy-btn.disabled {
  background: #bdc3c7;
  cursor: not-allowed;
}
</style>