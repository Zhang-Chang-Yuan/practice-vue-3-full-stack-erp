<template>
  <el-container class="app-wrapper">
    <el-aside width="220px" class="sidebar">
      <div class="logo">
        <span class="logo-mark">E</span>
        <span class="logo-text">ERP 练习台</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        router
        background-color="#29323f"
        text-color="#c0c4cc"
        active-text-color="#409eff"
      >
        <!-- 菜单项：由 routes 表自动生成，避免写死一堆 el-menu-item -->
        <el-menu-item v-for="item in menuList" :key="item.path" :index="'/' + item.path">
          <!-- TODO V04-1：把这里的占位方块换成动态图标 -->
          <!-- 提示：<component :is="item.meta.icon" /> 配合 main.js 里的全局图标注册可以直接用 -->
          <span class="menu-icon-placeholder">□</span>
          <span>{{ item.meta.title }}</span>
        </el-menu-item>
      </el-menu>

      <div class="sidebar-footer">
        练习项目 v1.0
        <br />
        Vue 3 + Element Plus
      </div>
    </el-aside>

    <el-container>
      <el-header class="navbar">
        <div class="breadcrumb">
          <el-icon><HomeFilled /></el-icon>
          <span class="crumb-root">首页</span>
          <el-icon class="crumb-sep"><ArrowRight /></el-icon>
          <span class="crumb-title">{{ route.meta.title || '工作台' }}</span>
        </div>

        <el-dropdown @command="handleCommand">
          <span class="user-info">
            <el-icon><UserFilled /></el-icon>
            {{ userStore.nickname }}
            <el-icon><CaretBottom /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>

      <el-main class="app-main">
        <!--
          TODO V24：页面缓存
            1) 改成 <router-view v-slot="{ Component }"> + <keep-alive :include="cachedViews"> 的写法
            2) cachedViews 从路由 meta.keepAlive 来（例如客户、订单、工单三个列表页设 true）
            3) 被缓存的页面里用 onActivated 决定「回来时要不要刷新列表」，
               避免「切走再回来数据还是旧的」或者「每次都重新请求」两种极端
          验收：在客户列表翻到第 2 页 → 去工单 → 再回来，还在第 2 页且滚动位置保留
        -->
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { routes } from '@/router'
import { useUserStore } from '@/store/modules/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 业务菜单 = Layout 的 children（登录页不在菜单里）
const menuList = computed(() => {
  const layoutRoute = routes.find((r) => r.path === '/')
  return (layoutRoute?.children || []).filter((r) => !r.meta?.hidden)
})

// 菜单高亮
// TODO V04-2：子页面（例如订单详情 /erp/salesOrder/detail/1）应该高亮它的父菜单
//   思路：如果 route.path 以某个菜单 path 开头，就返回该菜单的 '/' + path
const activeMenu = computed(() => route.path)

function handleCommand(command) {
  if (command === 'logout') {
    userStore.logout()
    router.push('/login')
  }
}
</script>

<style scoped>
.app-wrapper {
  height: 100vh;
}

.sidebar {
  background: #29323f;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.logo {
  height: 56px;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 0 16px;
  color: #fff;
  font-weight: 600;
  letter-spacing: 1px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
}

.logo-mark {
  display: inline-flex;
  width: 24px;
  height: 24px;
  border-radius: 4px;
  background: #409eff;
  align-items: center;
  justify-content: center;
  font-size: 14px;
}

.sidebar :deep(.el-menu) {
  border-right: none;
  flex: 1;
}

.sidebar :deep(.el-menu-item.is-active) {
  background: #1f2d3d !important;
  border-right: 3px solid #409eff;
}

.menu-icon-placeholder {
  display: inline-block;
  width: 24px;
  text-align: center;
  margin-right: 4px;
  color: #7a8699;
}

.sidebar-footer {
  padding: 12px 16px;
  font-size: 12px;
  line-height: 18px;
  color: #7a8699;
  border-top: 1px solid rgba(255, 255, 255, 0.06);
}

.navbar {
  height: 56px;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  padding: 0 16px;
}

.breadcrumb {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: #606266;
}

.crumb-root {
  color: #909399;
}

.crumb-title {
  color: #303133;
  font-weight: 500;
}

.crumb-sep {
  font-size: 12px;
  color: #c0c4cc;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  font-size: 14px;
  color: #303133;
  outline: none;
}

.app-main {
  background: #f5f7fa;
  padding: 0;
  overflow-y: auto;
}
</style>
