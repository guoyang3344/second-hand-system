<template>
  <el-container class="dashboard-container">
    <el-aside width="220px" class="aside">
      <div class="logo">
        <el-icon><Management /></el-icon>
        <span>管理后台</span>
      </div>
      
      <el-menu
        :default-active="activeMenu"
        background-color="#001529"
        text-color="#fff"
        active-text-color="#409eff"
        router
      >
        <el-sub-menu index="product">
          <template #title>
            <el-icon><Goods /></el-icon>
            <span>商品管理</span>
          </template>
          <el-menu-item index="/admin/dashboard/product">商品列表</el-menu-item>
          <el-menu-item index="/admin/dashboard/product/add">发布商品</el-menu-item>
        </el-sub-menu>

        <el-menu-item index="/admin/dashboard/order">
          <el-icon><Document /></el-icon>
          <span>订单管理</span>
        </el-menu-item>

        <el-menu-item index="/admin/dashboard/user">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>

        <el-menu-item index="/admin/dashboard/admin">
          <el-icon><UserFilled /></el-icon>
          <span>管理员管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item
              v-for="item in breadcrumbs"
              :key="item.path"
              :to="item.path"
            >
              {{ item.name }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" class="avatar">
                <el-icon><UserFilled /></el-icon>
              </el-avatar>
              <span class="username">{{ userStore.userInfo.nickname || userStore.userInfo.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="home">
                  <el-icon><HomeFilled /></el-icon>
                  返回前台
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessageBox, ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activeMenu = computed(() => {
  return route.path
})

const breadcrumbMap = {
  '/admin/dashboard/product': [
    { path: '/admin/dashboard', name: '首页' },
    { path: '/admin/dashboard/product', name: '商品管理' }
  ],
  '/admin/dashboard/product/add': [
    { path: '/admin/dashboard', name: '首页' },
    { path: '/admin/dashboard/product', name: '商品管理' },
    { path: '/admin/dashboard/product/add', name: '发布商品' }
  ],
  '/admin/dashboard/order': [
    { path: '/admin/dashboard', name: '首页' },
    { path: '/admin/dashboard/order', name: '订单管理' }
  ],
  '/admin/dashboard/user': [
    { path: '/admin/dashboard', name: '首页' },
    { path: '/admin/dashboard/user', name: '用户管理' }
  ],
  '/admin/dashboard/admin': [
    { path: '/admin/dashboard', name: '首页' },
    { path: '/admin/dashboard/admin', name: '管理员管理' }
  ]
}

const breadcrumbs = computed(() => {
  const path = route.path
  if (path.startsWith('/admin/dashboard/product/edit')) {
    return [
      { path: '/admin/dashboard', name: '首页' },
      { path: '/admin/dashboard/product', name: '商品管理' },
      { path: path, name: '编辑商品' }
    ]
  }
  return breadcrumbMap[path] || [
    { path: '/admin/dashboard', name: '首页' }
  ]
})

const handleCommand = (command) => {
  if (command === 'home') {
    router.push('/home')
  } else if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      userStore.logout()
      ElMessage.success('已退出登录')
      router.push('/admin/login')
    }).catch(() => {})
  }
}

watch(
  () => route.path,
  (newPath) => {
    document.title = getPageTitle(newPath)
  },
  { immediate: true }
)

const getPageTitle = (path) => {
  const titleMap = {
    '/admin/dashboard/product': '商品管理 - 管理后台',
    '/admin/dashboard/product/add': '发布商品 - 管理后台',
    '/admin/dashboard/order': '订单管理 - 管理后台',
    '/admin/dashboard/user': '用户管理 - 管理后台',
    '/admin/dashboard/admin': '管理员管理 - 管理后台'
  }
  if (path.startsWith('/admin/dashboard/product/edit')) {
    return '编辑商品 - 管理后台'
  }
  return titleMap[path] || '管理后台'
}
</script>

<style scoped>
.dashboard-container {
  height: 100vh;
}

.aside {
  background: #001529;
  overflow-x: hidden;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  font-size: 18px;
  font-weight: bold;
  color: white;
  border-bottom: 1px solid #002140;
}

.logo .el-icon {
  font-size: 24px;
}

:deep(.el-menu) {
  border-right: none;
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: white;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.1);
  padding: 0 20px;
}

.header-left {
  display: flex;
  align-items: center;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
}

.avatar {
  background: #409eff;
}

.username {
  font-size: 14px;
  color: #333;
}

.main {
  background: #f0f2f5;
  overflow-y: auto;
}
</style>
