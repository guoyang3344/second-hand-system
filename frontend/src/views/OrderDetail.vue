<template>
  <div class="order-detail-container">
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
        <el-button text @click="$router.push('/order')">
          <el-icon><Document /></el-icon>
          我的订单
        </el-button>
        <el-button text @click="handleLogout">退出登录</el-button>
      </div>
    </el-header>

    <el-main class="main">
      <el-card v-loading="loading" class="order-detail-card">
        <template #header>
          <div class="card-header">
            <span>订单详情</span>
            <el-tag :type="getStatusType(order.status)" size="large">
              {{ getStatusText(order.status) }}
            </el-tag>
          </div>
        </template>

        <div v-if="order.id">
          <div class="status-section">
            <el-steps :active="getStepStatus(order.status)" finish-status="success" align-center>
              <el-step title="提交订单" />
              <el-step title="支付订单" />
              <el-step title="商家发货" />
              <el-step title="确认收货" />
            </el-steps>
          </div>

          <el-divider />

          <div class="receiver-section">
            <h3>收货信息</h3>
            <div class="receiver-info">
              <div class="info-item">
                <span class="label">收货人：</span>
                <span class="value">{{ order.receiverName }}</span>
              </div>
              <div class="info-item">
                <span class="label">联系电话：</span>
                <span class="value">{{ order.receiverPhone }}</span>
              </div>
              <div class="info-item">
                <span class="label">收货地址：</span>
                <span class="value">{{ order.receiverAddress }}</span>
              </div>
            </div>
          </div>

          <el-divider />

          <div class="product-section">
            <h3>商品信息</h3>
            <div class="product-item" @click="goToProduct(order.productId)">
              <div class="product-image">
                <img :src="order.productImage || defaultImage" alt="" />
              </div>
              <div class="product-info">
                <div class="product-name">{{ order.productName }}</div>
                <div class="product-price">
                  <span>单价：¥{{ order.productPrice }}</span>
                  <span>数量：{{ order.quantity }} 件</span>
                </div>
              </div>
              <div class="product-amount">
                <div class="label">小计</div>
                <div class="amount">¥{{ order.totalAmount }}</div>
              </div>
            </div>
          </div>

          <el-divider />

          <div class="order-info-section">
            <h3>订单信息</h3>
            <div class="order-info-list">
              <div class="info-item">
                <span class="label">订单编号：</span>
                <span class="value">{{ order.orderNo }}</span>
              </div>
              <div class="info-item">
                <span class="label">创建时间：</span>
                <span class="value">{{ formatTime(order.createTime) }}</span>
              </div>
              <div class="info-item" v-if="order.payTime">
                <span class="label">支付时间：</span>
                <span class="value">{{ formatTime(order.payTime) }}</span>
              </div>
              <div class="info-item" v-if="order.deliveryTime">
                <span class="label">发货时间：</span>
                <span class="value">{{ formatTime(order.deliveryTime) }}</span>
              </div>
              <div class="info-item" v-if="order.receiveTime">
                <span class="label">收货时间：</span>
                <span class="value">{{ formatTime(order.receiveTime) }}</span>
              </div>
              <div class="info-item" v-if="order.remark">
                <span class="label">备注：</span>
                <span class="value">{{ order.remark }}</span>
              </div>
            </div>
          </div>

          <el-divider />

          <div class="total-section">
            <div class="total-info">
              <span class="label">订单总额：</span>
              <span class="total-price">¥{{ order.totalAmount }}</span>
            </div>
          </div>

          <div class="action-section">
            <el-button @click="goBack">
              <el-icon><Back /></el-icon>
              返回订单列表
            </el-button>
            <template v-if="order.status === 0">
              <el-button type="primary" :loading="payLoading" @click="handlePay">
                去付款
              </el-button>
              <el-button @click="handleCancel">
                取消订单
              </el-button>
            </template>
          </div>
        </div>

        <el-empty v-else description="订单不存在" />
      </el-card>
    </el-main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getOrderDetail, payOrder, cancelOrder } from '@/api/order'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const payLoading = ref(false)
const order = ref({})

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

const getStepStatus = (status) => {
  if (status === 0) return 0
  if (status === 1) return 1
  if (status === 2) return 2
  if (status === 3) return 3
  return 0
}

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString()
}

const loadOrder = async () => {
  const id = route.params.id
  if (!id) return

  loading.value = true
  try {
    const res = await getOrderDetail(id)
    order.value = res.data
  } catch (error) {
    console.error('加载订单详情失败:', error)
    ElMessage.error('订单不存在或已被删除')
  } finally {
    loading.value = false
  }
}

const goToProduct = (productId) => {
  router.push(`/product/${productId}`)
}

const goBack = () => {
  router.push('/order')
}

const handlePay = async () => {
  try {
    await ElMessageBox.confirm('确认要支付该订单吗？', '支付确认', {
      confirmButtonText: '确认支付',
      cancelButtonText: '取消',
      type: 'warning'
    })

    payLoading.value = true
    await payOrder(order.value.id)
    ElMessage.success('支付成功')
    loadOrder()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('支付失败:', error)
    }
  } finally {
    payLoading.value = false
  }
}

const handleCancel = async () => {
  try {
    await ElMessageBox.confirm('确认要取消该订单吗？', '取消确认', {
      confirmButtonText: '确认取消',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await cancelOrder(order.value.id)
    ElMessage.success('订单已取消')
    loadOrder()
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
  loadOrder()
})
</script>

<style scoped>
.order-detail-container {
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

.order-detail-card {
  max-width: 900px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header span {
  font-weight: bold;
  font-size: 18px;
}

.status-section {
  padding: 20px 0;
}

.receiver-section h3,
.product-section h3,
.order-info-section h3 {
  font-size: 16px;
  color: #333;
  margin: 0 0 15px 0;
}

.receiver-info {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
}

.info-item {
  display: flex;
  align-items: center;
}

.info-item .label {
  color: #999;
  font-size: 14px;
}

.info-item .value {
  color: #333;
  font-size: 14px;
}

.product-item {
  display: flex;
  align-items: center;
  padding: 15px;
  background: #fafafa;
  border-radius: 8px;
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

.product-info {
  flex: 1;
  padding: 0 20px;
}

.product-name {
  font-size: 14px;
  color: #333;
  margin-bottom: 8px;
}

.product-price {
  font-size: 14px;
  color: #999;
  display: flex;
  gap: 30px;
}

.product-amount {
  text-align: right;
}

.product-amount .label {
  font-size: 12px;
  color: #999;
  margin-bottom: 5px;
}

.product-amount .amount {
  font-size: 18px;
  font-weight: bold;
  color: #e64340;
}

.order-info-list {
  display: flex;
  flex-wrap: wrap;
  gap: 20px 40px;
}

.total-section {
  padding: 20px 0;
}

.total-info {
  display: flex;
  justify-content: flex-end;
  align-items: baseline;
}

.total-info .label {
  font-size: 16px;
  color: #999;
  margin-right: 10px;
}

.total-price {
  font-size: 24px;
  font-weight: bold;
  color: #e64340;
}

.action-section {
  display: flex;
  justify-content: flex-end;
  gap: 15px;
  padding-top: 20px;
  border-top: 1px solid #eee;
}
</style>
