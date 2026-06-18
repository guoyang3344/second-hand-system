<template>
  <div class="order-list-container">
    <h2>我的订单</h2>
    <div v-if="isLoggedIn" class="order-list">
      <div v-for="order in orders" :key="order.id" class="order-card">
        <div class="order-header">
          <span class="order-id">订单号: {{ order.id }}</span>
          <span :class="['order-status', getStatusClass(order.status)]">
            {{ getStatusText(order.status) }}
          </span>
        </div>
        <div class="order-content">
          <p>商品ID: {{ order.productId }}</p>
          <p>价格: ¥{{ order.price }}</p>
          <p>下单时间: {{ order.createTime }}</p>
        </div>
      </div>
    </div>
    <div v-else class="login-message">
      <p>请先登录查看订单</p>
      <router-link to="/login" class="login-link">立即登录</router-link>
    </div>
    <div v-if="isLoggedIn && orders.length === 0" class="empty-message">
      暂无订单
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import { orderAPI } from '../api';

const orders = ref([]);

const isLoggedIn = computed(() => {
  return localStorage.getItem('user') !== null;
});

onMounted(async () => {
  if (isLoggedIn.value) {
    const user = JSON.parse(localStorage.getItem('user'));
    try {
      const response = await orderAPI.getList(user.id);
      if (response.code === 200) {
        orders.value = response.data;
      }
    } catch (error) {
      console.error('获取订单列表失败:', error);
    }
  }
});

const getStatusText = (status) => {
  switch (status) {
    case 0:
      return '待支付';
    case 1:
      return '已支付';
    case 2:
      return '已完成';
    case 3:
      return '已取消';
    default:
      return '未知状态';
  }
};

const getStatusClass = (status) => {
  switch (status) {
    case 0:
      return 'status-pending';
    case 1:
      return 'status-paid';
    case 2:
      return 'status-completed';
    case 3:
      return 'status-cancelled';
    default:
      return '';
  }
};
</script>

<style scoped>
.order-list-container {
  padding: 20px;
}

h2 {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
}

.order-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.order-card {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.1);
  padding: 20px;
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
  font-weight: bold;
  color: #333;
}

.order-status {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: bold;
}

.status-pending {
  background-color: #fff3cd;
  color: #856404;
}

.status-paid {
  background-color: #d1ecf1;
  color: #0c5460;
}

.status-completed {
  background-color: #d4edda;
  color: #155724;
}

.status-cancelled {
  background-color: #f8d7da;
  color: #721c24;
}

.order-content {
  color: #666;
  line-height: 1.6;
}

.login-message {
  text-align: center;
  padding: 100px;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.1);
}

.login-message p {
  margin-bottom: 20px;
  color: #666;
  font-size: 16px;
}

.login-link {
  display: inline-block;
  padding: 8px 20px;
  background-color: #4CAF50;
  color: white;
  text-decoration: none;
  border-radius: 4px;
  font-size: 14px;
  transition: background-color 0.3s ease;
}

.login-link:hover {
  background-color: #45a049;
}

.empty-message {
  text-align: center;
  padding: 100px;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.1);
  color: #999;
  font-size: 18px;
}
</style>
