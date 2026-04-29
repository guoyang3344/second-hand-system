<template>
  <div class="orders-container">
    <header class="header">
      <div class="header-content">
        <button class="back-btn" @click="goBack">← 返回</button>
        <h1>我的订单</h1>
      </div>
    </header>

    <div class="orders-content">
      <div class="order-list" v-if="orders.length > 0">
        <div class="order-card" v-for="order in orders" :key="order.id">
          <div class="order-header">
            <span class="order-id">订单号：{{ order.id }}</span>
            <span :class="['order-status', order.status === 0 ? 'pending' : order.status === 1 ? 'paid' : 'completed']">
              {{ order.status === 0 ? '待支付' : order.status === 1 ? '已支付' : '已完成' }}
            </span>
          </div>
          <div class="order-info">
            <div class="order-product">
              <img :src="getProductImage(order.productId)" alt="商品图片" class="order-product-image" />
              <div class="order-product-info">
                <p class="order-product-name">{{ getProductName(order.productId) }}</p>
                <p class="order-product-price">¥{{ order.price }}</p>
              </div>
            </div>
            <div class="order-total">
              <p>下单时间：{{ formatTime(order.createTime) }}</p>
            </div>
          </div>
          <div class="order-actions">
            <button v-if="order.status === 0" class="action-btn pay-btn" @click="handlePay(order.id)">立即支付</button>
            <button v-if="order.status === 1" class="action-btn confirm-btn" @click="handleConfirm(order.id)">确认收货</button>
          </div>
        </div>
      </div>
      <div class="empty-state" v-else>
        <p>暂无订单</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { orderAPI, productAPI } from '../api'
import { useRouter } from 'vue-router'

const router = useRouter()
const orders = ref([])
const products = ref({})

const loadOrders = async () => {
  const user = JSON.parse(localStorage.getItem('user'))
  try {
    const response = await orderAPI.getByUserId(user.id)
    if (response.code === 200) {
      orders.value = response.data
      await loadProducts()
    }
  } catch (error) {
    console.error('加载订单失败:', error)
  }
}

const loadProducts = async () => {
  try {
    const response = await productAPI.getAll()
    if (response.code === 200) {
      response.data.forEach(p => {
        products.value[p.id] = p
      })
    }
  } catch (error) {
    console.error('加载商品失败:', error)
  }
}

const getProductName = (productId) => {
  return products.value[productId]?.name || '未知商品'
}

const getProductImage = (productId) => {
  return products.value[productId]?.imageUrl || 'https://via.placeholder.com/100'
}

const formatTime = (time) => {
  return new Date(time).toLocaleString('zh-CN')
}

const goBack = () => {
  router.push('/home')
}

const handlePay = async (orderId) => {
  try {
    const response = await orderAPI.updateStatus(orderId, 1)
    if (response.code === 200) {
      alert('支付成功！')
      loadOrders()
    } else {
      alert(response.message)
    }
  } catch (error) {
    alert('支付失败，请重试')
  }
}

const handleConfirm = async (orderId) => {
  try {
    const response = await orderAPI.updateStatus(orderId, 2)
    if (response.code === 200) {
      alert('确认收货成功！')
      loadOrders()
    } else {
      alert(response.message)
    }
  } catch (error) {
    alert('操作失败，请重试')
  }
}

onMounted(() => {
  loadOrders()
})
</script>

<style scoped>
.orders-container {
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

.orders-content {
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
}

.order-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.order-card {
  background: white;
  border-radius: 10px;
  padding: 20px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.08);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid #eee;
}

.order-id {
  font-size: 14px;
  color: #666;
}

.order-status {
  padding: 5px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.order-status.pending {
  background: #f39c12;
  color: white;
}

.order-status.paid {
  background: #3498db;
  color: white;
}

.order-status.completed {
  background: #27ae60;
  color: white;
}

.order-info {
  margin-bottom: 15px;
}

.order-product {
  display: flex;
  gap: 15px;
}

.order-product-image {
  width: 100px;
  height: 100px;
  object-fit: cover;
  border-radius: 8px;
}

.order-product-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.order-product-name {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 8px;
  color: #333;
}

.order-product-price {
  font-size: 18px;
  font-weight: bold;
  color: #e74c3c;
}

.order-total {
  margin-top: 10px;
  color: #888;
  font-size: 14px;
}

.order-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.action-btn {
  padding: 10px 20px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  transition: opacity 0.3s;
}

.action-btn:hover {
  opacity: 0.9;
}

.pay-btn {
  background: linear-gradient(135deg, #e74c3c 0%, #c0392b 100%);
  color: white;
}

.confirm-btn {
  background: linear-gradient(135deg, #27ae60 0%, #1e8449 100%);
  color: white;
}

.empty-state {
  text-align: center;
  padding: 60px 0;
  background: white;
  border-radius: 10px;
  color: #999;
  font-size: 16px;
}
</style>