<template>
  <div class="admin-container">
    <header class="header">
      <div class="header-content">
        <h1>管理员后台</h1>
        <div class="user-info">
          <span>欢迎, {{ user.username }}</span>
          <button class="logout-btn" @click="handleLogout">退出登录</button>
        </div>
      </div>
    </header>

    <div class="admin-content">
      <div class="sidebar">
        <button :class="['sidebar-btn', { active: activeTab === 'products' }]" @click="activeTab = 'products'">商品管理</button>
        <button :class="['sidebar-btn', { active: activeTab === 'add' }]" @click="activeTab = 'add'">发布商品</button>
        <button :class="['sidebar-btn', { active: activeTab === 'orders' }]" @click="activeTab = 'orders'">订单管理</button>
      </div>

      <div class="main-content">
        <div v-if="activeTab === 'products'">
          <h2>商品列表</h2>
          <table class="data-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>名称</th>
                <th>价格</th>
                <th>状态</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="product in products" :key="product.id">
                <td>{{ product.id }}</td>
                <td>{{ product.name }}</td>
                <td>¥{{ product.price }}</td>
                <td>{{ product.status === 1 ? '在售' : '已售出' }}</td>
                <td>
                  <button class="edit-btn" @click="editProduct(product)">编辑</button>
                  <button class="delete-btn" @click="deleteProduct(product.id)">删除</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <div v-if="activeTab === 'add'">
          <h2>{{ editingProduct ? '编辑商品' : '发布商品' }}</h2>
          <form @submit.prevent="handleSubmit" class="product-form">
            <div class="form-group">
              <label>商品名称</label>
              <input v-model="form.name" type="text" placeholder="请输入商品名称" required />
            </div>
            <div class="form-group">
              <label>商品描述</label>
              <textarea v-model="form.description" placeholder="请输入商品描述" rows="4"></textarea>
            </div>
            <div class="form-group">
              <label>商品价格</label>
              <input v-model="form.price" type="number" placeholder="请输入商品价格" step="0.01" required />
            </div>
            <div class="form-group">
              <label>图片URL</label>
              <input v-model="form.imageUrl" type="text" placeholder="请输入商品图片URL" />
            </div>
            <button type="submit" class="submit-btn">{{ editingProduct ? '保存修改' : '发布商品' }}</button>
            <button v-if="editingProduct" type="button" class="cancel-btn" @click="cancelEdit">取消</button>
          </form>
        </div>

        <div v-if="activeTab === 'orders'">
          <h2>订单列表</h2>
          <table class="data-table">
            <thead>
              <tr>
                <th>订单ID</th>
                <th>用户ID</th>
                <th>商品ID</th>
                <th>价格</th>
                <th>状态</th>
                <th>下单时间</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="order in orders" :key="order.id">
                <td>{{ order.id }}</td>
                <td>{{ order.userId }}</td>
                <td>{{ order.productId }}</td>
                <td>¥{{ order.price }}</td>
                <td>
                  <span :class="['status-badge', order.status === 0 ? 'pending' : order.status === 1 ? 'paid' : 'completed']">
                    {{ order.status === 0 ? '待支付' : order.status === 1 ? '已支付' : '已完成' }}
                  </span>
                </td>
                <td>{{ formatTime(order.createTime) }}</td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { productAPI, orderAPI } from '../api'
import { useRouter } from 'vue-router'

const router = useRouter()
const user = ref(JSON.parse(localStorage.getItem('user')))
const activeTab = ref('products')
const products = ref([])
const orders = ref([])
const editingProduct = ref(null)
const form = ref({
  name: '',
  description: '',
  price: '',
  imageUrl: ''
})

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

const loadOrders = async () => {
  try {
    const response = await orderAPI.getByUserId(user.value.id)
    if (response.code === 200) {
      orders.value = response.data
    }
  } catch (error) {
    console.error('加载订单失败:', error)
  }
}

const formatTime = (time) => {
  return new Date(time).toLocaleString('zh-CN')
}

const editProduct = (product) => {
  editingProduct.value = product
  form.value = {
    name: product.name,
    description: product.description,
    price: product.price.toString(),
    imageUrl: product.imageUrl || ''
  }
  activeTab.value = 'add'
}

const deleteProduct = async (id) => {
  if (confirm('确定要删除这个商品吗？')) {
    try {
      const response = await productAPI.delete(id)
      if (response.code === 200) {
        alert('删除成功')
        loadProducts()
      } else {
        alert(response.message)
      }
    } catch (error) {
      alert('删除失败')
    }
  }
}

const handleSubmit = async () => {
  try {
    const productData = {
      name: form.value.name,
      description: form.value.description,
      price: parseFloat(form.value.price),
      imageUrl: form.value.imageUrl,
      sellerId: user.value.id
    }

    if (editingProduct.value) {
      await productAPI.update(editingProduct.value.id, productData)
      alert('修改成功')
    } else {
      await productAPI.create(productData)
      alert('发布成功')
    }

    cancelEdit()
    loadProducts()
  } catch (error) {
    alert('操作失败')
  }
}

const cancelEdit = () => {
  editingProduct.value = null
  form.value = {
    name: '',
    description: '',
    price: '',
    imageUrl: ''
  }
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
.admin-container {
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
  max-width: 1400px;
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
}

.admin-content {
  display: flex;
  max-width: 1400px;
  margin: 20px auto;
  padding: 0 20px;
  gap: 20px;
}

.sidebar {
  width: 200px;
  background: white;
  border-radius: 10px;
  padding: 15px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.08);
}

.sidebar-btn {
  display: block;
  width: 100%;
  padding: 12px;
  margin-bottom: 10px;
  border: none;
  background: transparent;
  cursor: pointer;
  text-align: left;
  border-radius: 6px;
  transition: background 0.3s;
}

.sidebar-btn:hover {
  background: #f0f0f0;
}

.sidebar-btn.active {
  background: #667eea;
  color: white;
}

.main-content {
  flex: 1;
  background: white;
  border-radius: 10px;
  padding: 20px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.08);
}

.main-content h2 {
  margin-bottom: 20px;
  color: #333;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
}

.data-table th, .data-table td {
  padding: 12px;
  text-align: left;
  border-bottom: 1px solid #eee;
}

.data-table th {
  background: #f8f9fa;
  font-weight: 600;
}

.edit-btn, .delete-btn {
  padding: 6px 12px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  margin-right: 8px;
  font-size: 13px;
}

.edit-btn {
  background: #3498db;
  color: white;
}

.delete-btn {
  background: #e74c3c;
  color: white;
}

.product-form {
  max-width: 500px;
}

.form-group {
  margin-bottom: 15px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  color: #555;
}

.form-group input, .form-group textarea {
  width: 100%;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 14px;
}

.submit-btn {
  padding: 12px 30px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  margin-right: 10px;
}

.cancel-btn {
  padding: 12px 30px;
  background: #95a5a6;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
}

.status-badge {
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 12px;
}

.status-badge.pending {
  background: #f39c12;
  color: white;
}

.status-badge.paid {
  background: #3498db;
  color: white;
}

.status-badge.completed {
  background: #27ae60;
  color: white;
}
</style>