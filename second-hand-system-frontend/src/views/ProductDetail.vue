<template>
  <div class="product-detail-container">
    <div v-if="product" class="product-detail">
      <div class="product-image">
        <img :src="product.image" alt="商品图片">
      </div>
      <div class="product-info">
        <h2>{{ product.name }}</h2>
        <p class="product-price">¥{{ product.price }}</p>
        <p class="product-description">{{ product.description }}</p>
        <button v-if="isLoggedIn" @click="handleOrder" class="order-button">立即下单</button>
        <button v-else @click="goToLogin" class="login-button">请先登录</button>
      </div>
    </div>
    <div v-else class="loading-message">
      加载中...
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { productAPI, orderAPI } from '../api';

const route = useRoute();
const router = useRouter();
const product = ref(null);

const isLoggedIn = computed(() => {
  return localStorage.getItem('user') !== null;
});

onMounted(async () => {
  const productId = route.params.id;
  try {
    const response = await productAPI.getDetail(productId);
    if (response.code === 200) {
      product.value = response.data;
    }
  } catch (error) {
    console.error('获取商品详情失败:', error);
  }
});

const handleOrder = async () => {
  const user = JSON.parse(localStorage.getItem('user'));
  try {
    const orderData = {
      userId: user.id,
      productId: product.value.id,
      price: product.value.price
    };
    const response = await orderAPI.create(orderData);
    if (response.code === 200) {
      alert('下单成功');
      router.push('/orders');
    } else {
      alert('下单失败');
    }
  } catch (error) {
    console.error('下单失败:', error);
    alert('下单失败，请稍后重试');
  }
};

const goToLogin = () => {
  router.push('/login');
};
</script>

<style scoped>
.product-detail-container {
  padding: 20px;
}

.product-detail {
  display: flex;
  gap: 40px;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.1);
  padding: 30px;
}

.product-image {
  flex: 1;
}

.product-image img {
  width: 100%;
  height: 400px;
  object-fit: cover;
  border-radius: 8px;
}

.product-info {
  flex: 1;
}

.product-info h2 {
  margin-bottom: 20px;
  color: #333;
}

.product-price {
  font-size: 24px;
  font-weight: bold;
  color: #ff6b6b;
  margin-bottom: 20px;
}

.product-description {
  color: #666;
  line-height: 1.6;
  margin-bottom: 30px;
}

.order-button {
  padding: 12px 24px;
  background-color: #4CAF50;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 16px;
  cursor: pointer;
  transition: background-color 0.3s ease;
}

.order-button:hover {
  background-color: #45a049;
}

.login-button {
  padding: 12px 24px;
  background-color: #2196F3;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 16px;
  cursor: pointer;
  transition: background-color 0.3s ease;
}

.login-button:hover {
  background-color: #1976D2;
}

.loading-message {
  text-align: center;
  padding: 100px;
  color: #999;
  font-size: 18px;
}

@media (max-width: 768px) {
  .product-detail {
    flex-direction: column;
  }
  
  .product-image img {
    height: 300px;
  }
}
</style>
