<template>
  <div class="home-container">
    <el-header class="header">
      <div class="logo" @click="$router.push('/home')">
        <el-icon><ShoppingCart /></el-icon>
        <span>二手拍卖系统</span>
      </div>
      <div class="search-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索商品"
          style="width: 400px"
          @keyup.enter="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
      </div>
      <div class="nav-right">
        <template v-if="userStore.isLoggedIn && !userStore.isAdmin">
          <el-button text @click="$router.push('/order')">
            <el-icon><Document /></el-icon>
            我的订单
          </el-button>
          <el-button text @click="$router.push('/user')">
            <el-icon><User /></el-icon>
            {{ userStore.userInfo.nickname || userStore.userInfo.username }}
          </el-button>
          <el-button text @click="handleLogout">退出登录</el-button>
        </template>
        <template v-else-if="userStore.isLoggedIn && userStore.isAdmin">
          <el-button text @click="$router.push('/admin/dashboard')">进入后台</el-button>
          <el-button text @click="handleLogout">退出登录</el-button>
        </template>
        <template v-else>
          <el-button text @click="$router.push('/login')">登录</el-button>
          <el-button text @click="$router.push('/register')">注册</el-button>
        </template>
      </div>
    </el-header>

    <el-main class="main">
      <div class="category-bar">
        <el-radio-group v-model="selectedCategory" @change="handleCategoryChange">
          <el-radio-button label="all">全部</el-radio-button>
          <el-radio-button label="手机数码">手机数码</el-radio-button>
          <el-radio-button label="电脑办公">电脑办公</el-radio-button>
          <el-radio-button label="家用电器">家用电器</el-radio-button>
          <el-radio-button label="游戏设备">游戏设备</el-radio-button>
          <el-radio-button label="图书文具">图书文具</el-radio-button>
          <el-radio-button label="运动户外">运动户外</el-radio-button>
          <el-radio-button label="其他">其他</el-radio-button>
        </el-radio-group>
      </div>

      <div class="product-grid">
        <el-card
          v-for="product in productList"
          :key="product.id"
          class="product-card"
          @click="goToDetail(product.id)"
          shadow="hover"
        >
          <div class="product-image">
            <img :src="product.images?.split(',')[0] || defaultImage" alt="" />
          </div>
          <div class="product-info">
            <div class="product-name">{{ product.name }}</div>
            <div class="product-price">
              <span class="current-price">¥{{ product.price }}</span>
              <span class="original-price" v-if="product.originalPrice">¥{{ product.originalPrice }}</span>
            </div>
            <div class="product-meta">
              <span class="view-count">
                <el-icon><View /></el-icon>
                {{ product.viewCount }}次浏览
              </span>
              <span class="stock">库存: {{ product.stock }}</span>
            </div>
          </div>
        </el-card>
      </div>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[8, 16, 24]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadProducts"
          @current-change="loadProducts"
        />
      </div>
    </el-main>

    <el-footer class="footer">
      <p>© 2024 二手拍卖系统. All rights reserved.</p>
    </el-footer>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getProductList } from '@/api/product'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const searchKeyword = ref('')
const selectedCategory = ref('all')
const productList = ref([])
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)

const defaultImage = 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=product%20placeholder%20image%20gray%20background&image_size=square'

const loadProducts = async () => {
  const params = {
    pageNum: currentPage.value,
    pageSize: pageSize.value,
    keyword: searchKeyword.value || undefined,
    category: selectedCategory.value === 'all' ? undefined : selectedCategory.value
  }
  
  try {
    const res = await getProductList(params)
    productList.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('加载商品失败:', error)
  }
}

const handleSearch = () => {
  currentPage.value = 1
  loadProducts()
}

const handleCategoryChange = () => {
  currentPage.value = 1
  loadProducts()
}

const goToDetail = (id) => {
  router.push(`/product/${id}`)
}

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/home')
  }).catch(() => {})
}

onMounted(() => {
  loadProducts()
})
</script>

<style scoped>
.home-container {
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

.search-bar {
  display: flex;
  align-items: center;
  gap: 10px;
}

.nav-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.nav-right .el-button {
  color: white;
}

.nav-right .el-button:hover {
  color: #e6e6e6;
}

.main {
  flex: 1;
  padding: 20px 50px;
}

.category-bar {
  background: white;
  padding: 15px 20px;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 20px;
  margin-bottom: 20px;
}

.product-card {
  cursor: pointer;
  transition: transform 0.3s;
}

.product-card:hover {
  transform: translateY(-5px);
}

.product-image {
  height: 200px;
  overflow: hidden;
  border-radius: 4px;
  margin-bottom: 12px;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-name {
  font-size: 14px;
  color: #333;
  margin-bottom: 8px;
  height: 40px;
  line-height: 20px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.product-price {
  display: flex;
  align-items: baseline;
  gap: 8px;
  margin-bottom: 8px;
}

.current-price {
  font-size: 18px;
  font-weight: bold;
  color: #e64340;
}

.original-price {
  font-size: 12px;
  color: #999;
  text-decoration: line-through;
}

.product-meta {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #999;
}

.view-count {
  display: flex;
  align-items: center;
  gap: 4px;
}

.pagination-container {
  display: flex;
  justify-content: center;
  padding: 20px 0;
}

.footer {
  background: #333;
  color: #999;
  text-align: center;
  padding: 20px;
  font-size: 14px;
}
</style>
