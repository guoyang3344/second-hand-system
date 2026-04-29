<template>
  <div class="user-center-container">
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
      <el-card class="user-card">
        <template #header>
          <span>个人中心</span>
        </template>

        <el-form
          ref="userFormRef"
          :model="userForm"
          :rules="rules"
          label-width="100px"
          class="user-form"
        >
          <el-form-item label="用户名">
            <el-input v-model="userForm.username" disabled />
          </el-form-item>

          <el-form-item label="昵称" prop="nickname">
            <el-input v-model="userForm.nickname" placeholder="请输入昵称" />
          </el-form-item>

          <el-form-item label="手机号" prop="phone">
            <el-input v-model="userForm.phone" placeholder="请输入手机号" />
          </el-form-item>

          <el-form-item label="邮箱" prop="email">
            <el-input v-model="userForm.email" placeholder="请输入邮箱" />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" :loading="loading" @click="handleSubmit">
              保存修改
            </el-button>
            <el-button @click="resetForm">重置</el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <el-card class="stats-card">
        <template #header>
          <span>订单统计</span>
        </template>

        <el-row :gutter="20">
          <el-col :span="6">
            <div class="stat-item" @click="goToOrder(0)">
              <div class="stat-icon pending">
                <el-icon><Wallet /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-label">待付款</div>
                <div class="stat-value">{{ orderStats.pending }}</div>
              </div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-item" @click="goToOrder(1)">
              <div class="stat-icon paid">
                <el-icon><CircleCheck /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-label">已付款</div>
                <div class="stat-value">{{ orderStats.paid }}</div>
              </div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-item" @click="goToOrder(2)">
              <div class="stat-icon shipped">
                <el-icon><Truck /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-label">已发货</div>
                <div class="stat-value">{{ orderStats.shipped }}</div>
              </div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-item" @click="goToOrder(3)">
              <div class="stat-icon completed">
                <el-icon><SuccessFilled /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-label">已完成</div>
                <div class="stat-value">{{ orderStats.completed }}</div>
              </div>
            </div>
          </el-col>
        </el-row>
      </el-card>
    </el-main>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getUserInfo, updateUserInfo } from '@/api/user'
import { getOrderList } from '@/api/order'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const userFormRef = ref(null)
const loading = ref(false)

const userForm = reactive({
  username: '',
  nickname: '',
  phone: '',
  email: ''
})

const orderStats = reactive({
  pending: 0,
  paid: 0,
  shipped: 0,
  completed: 0
})

const rules = {
  nickname: [
    { max: 50, message: '昵称长度不能超过50个字符', trigger: 'blur' }
  ],
  phone: [
    { max: 20, message: '手机号长度不能超过20个字符', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' },
    { max: 100, message: '邮箱长度不能超过100个字符', trigger: 'blur' }
  ]
}

const loadUserInfo = async () => {
  try {
    const res = await getUserInfo()
    userForm.username = res.data.username || ''
    userForm.nickname = res.data.nickname || ''
    userForm.phone = res.data.phone || ''
    userForm.email = res.data.email || ''
  } catch (error) {
    console.error('加载用户信息失败:', error)
  }
}

const loadOrderStats = async () => {
  try {
    const promises = [0, 1, 2, 3].map(status => 
      getOrderList({ pageNum: 1, pageSize: 1, status })
    )
    const results = await Promise.all(promises)
    
    orderStats.pending = results[0].data.total || 0
    orderStats.paid = results[1].data.total || 0
    orderStats.shipped = results[2].data.total || 0
    orderStats.completed = results[3].data.total || 0
  } catch (error) {
    console.error('加载订单统计失败:', error)
  }
}

const handleSubmit = async () => {
  if (!userFormRef.value) return

  await userFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        await updateUserInfo(userForm)
        ElMessage.success('修改成功')
        loadUserInfo()
      } catch (error) {
        console.error('更新用户信息失败:', error)
      } finally {
        loading.value = false
      }
    }
  })
}

const resetForm = () => {
  if (userFormRef.value) {
    userFormRef.value.resetFields()
  }
}

const goToOrder = (status) => {
  router.push({
    path: '/order',
    query: status !== undefined ? { status } : {}
  })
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
  loadUserInfo()
  loadOrderStats()
})
</script>

<style scoped>
.user-center-container {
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

.user-card,
.stats-card {
  max-width: 800px;
  margin-bottom: 20px;
}

.user-card :deep(.el-card__header),
.stats-card :deep(.el-card__header) {
  font-weight: bold;
  font-size: 16px;
}

.user-form {
  max-width: 500px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 20px;
  background: #fafafa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.stat-item:hover {
  background: #f0f2f5;
  transform: translateY(-2px);
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: white;
}

.stat-icon.pending {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
}

.stat-icon.paid {
  background: linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%);
}

.stat-icon.shipped {
  background: linear-gradient(135deg, #6366f1 0%, #4f46e5 100%);
}

.stat-icon.completed {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
}

.stat-label {
  font-size: 14px;
  color: #999;
  margin-bottom: 5px;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #333;
}
</style>
