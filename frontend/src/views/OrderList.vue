<template>
  <div class="order-list-container">
    <el-header class="header">
      <div class="logo" @click="$router.push('/home')">
        <el-icon><ShoppingCart /></el-icon>
        <span>二手拍卖系统</span>
      </div>
      <div class="nav-right">
        <el-button text @click="$router.push('/home')">
          <el-icon><HomeFilled /></el-icon>
          首页
        </el-button>
        <el-button text @click="$router.push('/user')">
          <el-icon><User /></el-icon>
          个人中心
        </el-button>
        <el-button text @click="handleLogout">退出登录</el-button>
      </div>
    </el-header>

    <el-main class="main">
      <el-card class="order-card">
        <template #header>
          <div class="card-header">
            <span>我的订单</span>
            <el-radio-group v-model="currentStatus" @change="handleStatusChange">
              <el-radio-button label="">全部</el-radio-button>
              <el-radio-button label="0">待付款</el-radio-button>
              <el-radio-button label="1">已付款</el-radio-button>
              <el-radio-button label="2">已发货</el-radio-button>
              <el-radio-button label="3">已完成</el-radio-button>
              <el-radio-button label="4">已取消</el-radio-button>
            </el-radio-group>
          </div>
        </template>

        <div v-loading="loading" class="order-list">
          <div v-if="orderList.length === 0" class="empty-container">
            <el-empty description="暂无订单">
              <el-button type="primary" @click="$router.push('/home')">去逛逛</el-button>
            </el-empty>
          </div>

          <div v-for="order in orderList" :key="order.id" class="order-item">
            <div class="order-header">
              <div class="order-info">
                <span class="order-no">订单号: {{ order.orderNo }}</span>
                <span class="create-time">{{ formatTime(order.createTime) }}</span>
              </div>
              <div class="order-status">
                <el-tag :type="getStatusType(order.status)">
                  {{ getStatusText(order.status) }}
                </el-tag>
              </div>
            </div>

            <div class="order-content">
              <div class="product-info" @click="goToProduct(order.productId)">
                <div class="product-image">
                  <img :src="order.productImage || defaultImage" alt="" />
                </div>
                <div class="product-detail">
                  <div class="product-name">{{ order.productName }}</div>
                  <div class="product-price">
                    ¥{{ order.productPrice }} × {{ order.quantity }}
                  </div>
                </div>
              </div>

              <div class="order-amount">
                <div class="label">订单金额</div>
                <div class="amount">¥{{ order.totalAmount }}</div>
              </div>

              <div class="order-actions">
                <el-button size="small" @click="goToDetail(order.id)">
                  查看详情
                </el-button>
                <template v-if="order.status === 0">
                  <el-button type="primary" size="small" @click="handlePay(order)">
                    去付款
                  </el-button>
                  <el-button size="small" @click="handleCancel(order)">
                    取消订单
                  </el-button>
                </template>
              </div>
            </div>
          </div>
        </div>

        <div class="pagination-container">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[5, 10, 20]"
            :total="total"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="loadOrders"
            @current-change="loadOrders"
          />
        </div>
      </el-card>
    </el-main>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getOrderList, payOrder, cancelOrder } from '@/api/order'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const currentStatus = ref('')
const orderList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const defaultImage = 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=product%20placeholder%20image%20gray%20background&image_size=square'

const statusMap = {
  0: { text: '待付款', type: 'warning' },
  1: { text: '已付款', type: 'primary' },
  2: { text: '已发货', type: 'info' },
  3: { text: '已完成', type: 'success' },
  4: { text: '已取消', type: 'danger' }
}

const getStatusText = (status) => {
  return statusMap[status]?.text || '未知状态'
}

const getStatusType = (status) => {
  return statusMap[status]?.type || 'info'
}

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString()
}

const loadOrders = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: currentPage.value,
      pageSize: pageSize.value,
      status: currentStatus.value !== '' ? parseInt(currentStatus.value) : undefined
    }
    const res = await getOrderList(params)
    orderList.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('加载订单失败:', error)
  } finally {
    loading.value = false
  }
}

const handleStatusChange = () => {
  currentPage.value = 1
  loadOrders()
}

const goToProduct = (productId) => {
  router.push(`/product/${productId}`)
}

const goToDetail = (orderId) => {
  router.push(`/order/${orderId}`)
}

const handlePay = async (order) => {
  try {
    await ElMessageBox.confirm('确认要支付该订单吗？', '支付确认', {
      confirmButtonText: '确认支付',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await payOrder(order.id)
    ElMessage.success('支付成功')
    loadOrders()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('支付失败:', error)
    }
  }
}

const handleCancel = async (order) => {
  try {
    await ElMessageBox.confirm('确认要取消该订单吗？', '取消确认', {
      confirmButtonText: '确认取消',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await cancelOrder(order.id)
    ElMessage.success('订单已取消')
    loadOrders()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消订单失败:', error)
    }
  }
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
  loadOrders()
})
</script>

<style scoped>
.order-list-container {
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

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header span {
  font-weight: bold;
  font-size: 16px;
}

.order-item {
  border: 1px solid #eee;
  border-radius: 8px;
  margin-bottom: 15px;
  overflow: hidden;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 20px;
  background: #fafafa;
  border-bottom: 1px solid #eee;
}

.order-info {
  display: flex;
  gap: 20px;
  font-size: 14px;
}

.order-no {
  color: #333;
}

.create-time {
  color: #999;
}

.order-content {
  display: flex;
  align-items: center;
  padding: 20px;
}

.product-info {
  display: flex;
  flex: 1;
  cursor: pointer;
}

.product-image {
  width: 80px;
  height: 80px;
  border-radius: 4px;
  overflow: hidden;
  flex-shrink: 0;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-detail {
  margin-left: 15px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.product-name {
  font-size: 14px;
  color: #333;
  margin-bottom: 8px;
}

.product-price {
  font-size: 14px;
  color: #999;
}

.order-amount {
  text-align: center;
  padding: 0 30px;
  border-left: 1px solid #eee;
}

.order-amount .label {
  font-size: 12px;
  color: #999;
  margin-bottom: 5px;
}

.order-amount .amount {
  font-size: 18px;
  font-weight: bold;
  color: #e64340;
}

.order-actions {
  padding: 0 0 0 30px;
  border-left: 1px solid #eee;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.empty-container {
  padding: 60px 0;
}

.pagination-container {
  display: flex;
  justify-content: center;
  padding: 20px 0 0 0;
}
</style>
