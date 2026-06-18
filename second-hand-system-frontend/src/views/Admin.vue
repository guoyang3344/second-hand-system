<template>
  <div class="admin-container">
    <h2>商品管理</h2>
    <div class="admin-content">
      <div class="product-form">
        <h3>{{ editingProduct ? '编辑商品' : '添加商品' }}</h3>
        <form @submit.prevent="handleSubmit">
          <div class="form-group">
            <label for="name">商品名称</label>
            <input type="text" id="name" v-model="form.name" required>
          </div>
          <div class="form-group">
            <label for="description">商品描述</label>
            <textarea id="description" v-model="form.description" required></textarea>
          </div>
          <div class="form-group">
            <label for="price">商品价格</label>
            <input type="number" id="price" v-model="form.price" step="0.01" required>
          </div>
          <div class="form-group">
            <label for="image">商品图片</label>
            <input type="text" id="image" v-model="form.image" required>
          </div>
          <button type="submit">{{ editingProduct ? '更新商品' : '添加商品' }}</button>
          <button type="button" v-if="editingProduct" @click="cancelEdit" class="cancel-button">取消</button>
        </form>
      </div>
      <div class="product-list">
        <h3>商品列表</h3>
        <table class="product-table">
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
              <td>{{ product.status === 1 ? '上架' : '下架' }}</td>
              <td>
                <button @click="editProduct(product)" class="edit-button">编辑</button>
                <button @click="deleteProduct(product.id)" class="delete-button">删除</button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { productAPI } from '../api';

const products = ref([]);
const editingProduct = ref(null);
const form = ref({
  name: '',
  description: '',
  price: '',
  image: ''
});

onMounted(async () => {
  await fetchProducts();
});

const fetchProducts = async () => {
  try {
    const response = await productAPI.getList();
    if (response.code === 200) {
      products.value = response.data;
    }
  } catch (error) {
    console.error('获取商品列表失败:', error);
  }
};

const handleSubmit = async () => {
  try {
    if (editingProduct.value) {
      // 编辑商品
      const response = await productAPI.update({
        ...form.value,
        id: editingProduct.value.id
      });
      if (response.code === 200) {
        alert('商品更新成功');
        await fetchProducts();
        cancelEdit();
      } else {
        alert('商品更新失败');
      }
    } else {
      // 添加商品
      const response = await productAPI.add(form.value);
      if (response.code === 200) {
        alert('商品添加成功');
        await fetchProducts();
        resetForm();
      } else {
        alert('商品添加失败');
      }
    }
  } catch (error) {
    console.error('操作失败:', error);
    alert('操作失败，请稍后重试');
  }
};

const editProduct = (product) => {
  editingProduct.value = product;
  form.value = {
    name: product.name,
    description: product.description,
    price: product.price,
    image: product.image
  };
};

const cancelEdit = () => {
  editingProduct.value = null;
  resetForm();
};

const deleteProduct = async (id) => {
  if (confirm('确定要删除这个商品吗？')) {
    try {
      const response = await productAPI.delete(id);
      if (response.code === 200) {
        alert('商品删除成功');
        await fetchProducts();
      } else {
        alert('商品删除失败');
      }
    } catch (error) {
      console.error('删除商品失败:', error);
      alert('删除失败，请稍后重试');
    }
  }
};

const resetForm = () => {
  form.value = {
    name: '',
    description: '',
    price: '',
    image: ''
  };
};
</script>

<style scoped>
.admin-container {
  padding: 20px;
}

h2 {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
}

.admin-content {
  display: flex;
  gap: 40px;
}

.product-form {
  flex: 1;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.1);
  padding: 20px;
}

.product-list {
  flex: 2;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.1);
  padding: 20px;
}

h3 {
  margin-bottom: 20px;
  color: #333;
}

.form-group {
  margin-bottom: 15px;
}

label {
  display: block;
  margin-bottom: 5px;
  font-weight: bold;
}

input, textarea {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
}

textarea {
  height: 100px;
  resize: vertical;
}

button {
  padding: 8px 16px;
  border: none;
  border-radius: 4px;
  font-size: 14px;
  cursor: pointer;
  transition: background-color 0.3s ease;
}

button[type="submit"] {
  background-color: #4CAF50;
  color: white;
  margin-right: 10px;
}

button[type="submit"]:hover {
  background-color: #45a049;
}

.cancel-button {
  background-color: #999;
  color: white;
}

.cancel-button:hover {
  background-color: #777;
}

.product-table {
  width: 100%;
  border-collapse: collapse;
}

.product-table th,
.product-table td {
  padding: 12px;
  text-align: left;
  border-bottom: 1px solid #eee;
}

.product-table th {
  background-color: #f5f5f5;
  font-weight: bold;
  color: #333;
}

.edit-button {
  background-color: #2196F3;
  color: white;
  margin-right: 5px;
}

.edit-button:hover {
  background-color: #1976D2;
}

.delete-button {
  background-color: #f44336;
  color: white;
}

.delete-button:hover {
  background-color: #d32f2f;
}

@media (max-width: 768px) {
  .admin-content {
    flex-direction: column;
  }
}
</style>
