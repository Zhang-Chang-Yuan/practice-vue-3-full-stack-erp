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
          <!-- main.js 已全局注册 @element-plus/icons-vue，图标名直接来自路由 meta.icon -->
          <el-icon><component :is="item.meta.icon" /></el-icon>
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
        <!-- 只缓存 meta.keepAlive === true 的列表页；组件 name 与路由 name 对齐 -->
        <router-view v-slot="{ Component }">
          <keep-alive :include="cachedViews">
            <component :is="Component" />
          </keep-alive>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { routes } from '@/router'
import { useUserStore } from '@/store/modules/user'

const route = useRoute()
const userStore = useUserStore()

// Layout 的 children（业务页面）；登录页不在 Layout 下
const layoutChildren = routes.find((r) => r.path === '/')?.children || []

// 业务菜单 = Layout 的 children（登录页不在菜单里）
const menuList = computed(() => layoutChildren.filter((r) => !r.meta?.hidden))

// keep-alive 的 include 匹配组件 name（与路由 name 保持一致），详情页等不缓存
const cachedViews = computed(() =>
  layoutChildren
    .filter((r) => r.meta?.keepAlive === true && !r.meta?.hidden && r.name)
    .map((r) => r.name)
)

// 菜单高亮：子页面（如订单详情 /erp/salesOrder/detail/1）高亮父菜单。
// el-menu 的 default-active 只认完全相等的 index，所以这里做「最长前缀匹配」。
const activeMenu = computed(() => {
  const fullPaths = menuList.value
    .map((r) => '/' + r.path)
    .sort((a, b) => b.length - a.length)
  const matched = fullPaths.find(
    (full) => route.path === full || route.path.startsWith(full + '/')
  )
  return matched || route.path
})

async function handleCommand(command) {
  if (command === 'logout') {
    // logout 内部会清空登录态并跳转 /login
    await userStore.logout()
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
