<template>
  <div class="home-container">
    <h2>二手商品列表</h2>
    <div class="product-list">
      <div v-for="product in products" :key="product.id" class="product-card">
        <img :src="product.image" alt="商品图片" class="product-image">
        <h3>{{ product.name }}</h3>
        <p class="product-price">¥{{ product.price }}</p>
        <p class="product-description">{{ product.description }}</p>
        <router-link :to="`/product/${product.id}`" class="view-detail">查看详情</router-link>
      </div>
    </div>
    <div v-if="products.length === 0" class="empty-message">
      暂无商品
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { productAPI } from '../api';

const products = ref([]);

onMounted(async () => {
  try {
    const response = await productAPI.getList();
    if (response.code === 200) {
      products.value = response.data;
    }
  } catch (error) {
    console.error('获取商品列表失败:', error);
  }
});
</script>

<style scoped>
.home-container {
  padding: 20px;
}

h2 {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
}

.product-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.product-card {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.1);
  padding: 20px;
  transition: transform 0.3s ease;
}

.product-card:hover {
  transform: translateY(-5px);
}

.product-image {
  width: 100%;
  height: 200px;
  object-fit: cover;
  border-radius: 4px;
  margin-bottom: 15px;
}

.product-card h3 {
  margin-bottom: 10px;
  color: #333;
}

.product-price {
  font-size: 18px;
  font-weight: bold;
  color: #ff6b6b;
  margin-bottom: 10px;
}

.product-description {
  color: #666;
  margin-bottom: 15px;
  line-height: 1.5;
}

.view-detail {
  display: inline-block;
  padding: 8px 16px;
  background-color: #4CAF50;
  color: white;
  text-decoration: none;
  border-radius: 4px;
  font-size: 14px;
  transition: background-color 0.3s ease;
}

.view-detail:hover {
  background-color: #45a049;
}

.empty-message {
  text-align: center;
  padding: 50px;
  color: #999;
  font-size: 18px;
}
</style>
