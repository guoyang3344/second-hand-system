<template>
  <div class="home-container">
    <header class="header">
      <div class="header-content">
        <h1>二手拍卖系统</h1>
        <div class="user-info">
          <span>欢迎, {{ user.username }}</span>
          <button class="logout-btn" @click="handleLogout">退出登录</button>
        </div>
      </div>
    </header>

    <nav class="nav">
      <button :class="['nav-btn', { active: activeNav === 'products' }]" @click="activeNav = 'products'">商品列表</button>
      <button :class="['nav-btn', { active: activeNav === 'orders' }]" @click="goToOrders">我的订单</button>
    </nav>

    <div class="content" v-if="activeNav === 'products'">
      <div class="product-grid">
        <div class="product-card" v-for="product in products" :key="product.id" @click="goToProduct(product.id)">
          <img :src="product.imageUrl || 'https://via.placeholder.com/200'" alt="商品图片" class="product-image" />
          <div class="product-info">
            <h3 class="product-name">{{ product.name }}</h3>
            <p class="product-price">¥{{ product.price }}</p>
            <p class="product-desc">{{ product.description }}</p>
            <span :class="['product-status', { sold: product.status === 2 }]">
              {{ product.status === 1 ? '在售' : '已售出' }}
            </span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { productAPI } from '../api'
import { useRouter } from 'vue-router'

const router = useRouter()
const user = ref(JSON.parse(localStorage.getItem('user')))
const products = ref([])
const activeNav = ref('products')

const loadProducts = async () => {
  try {
    const response = await productAPI.getAll()
    if (response.code === 200) {
      products.value = response.data
    }
  } catch (error) {
    console.error('加载商品失败:', error)
  }
}

const goToProduct = (id) => {
  router.push(`/product/${id}`)
}

const goToOrders = () => {
  router.push('/orders')
}

const handleLogout = () => {
  localStorage.removeItem('user')
  router.push('/login')
}

onMounted(() => {
  loadProducts()
})
</script>

<style scoped>
.home-container {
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
  justify-content: space-between;
  align-items: center;
  max-width: 1200px;
  margin: 0 auto;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.logout-btn {
  padding: 8px 16px;
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 4px;
  color: white;
  cursor: pointer;
  transition: background 0.3s;
}

.logout-btn:hover {
  background: rgba(255, 255, 255, 0.3);
}

.nav {
  background: white;
  padding: 10px 20px;
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
}

.nav-btn {
  padding: 10px 20px;
  margin-right: 10px;
  border: none;
  background: transparent;
  cursor: pointer;
  font-size: 14px;
  color: #666;
  border-radius: 4px;
  transition: all 0.3s;
}

.nav-btn:hover {
  background: #f0f0f0;
}

.nav-btn.active {
  background: #667eea;
  color: white;
}

.content {
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.product-card {
  background: white;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.08);
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
}

.product-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 20px rgba(0, 0, 0, 0.15);
}

.product-image {
  width: 100%;
  height: 200px;
  object-fit: cover;
}

.product-info {
  padding: 15px;
}

.product-name {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 8px;
  color: #333;
}

.product-price {
  font-size: 20px;
  font-weight: bold;
  color: #e74c3c;
  margin-bottom: 8px;
}

.product-desc {
  font-size: 13px;
  color: #666;
  margin-bottom: 10px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.product-status {
  display: inline-block;
  padding: 4px 10px;
  background: #27ae60;
  color: white;
  font-size: 12px;
  border-radius: 20px;
}

.product-status.sold {
  background: #95a5a6;
}
</style>