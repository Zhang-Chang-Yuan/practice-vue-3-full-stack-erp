import { createRouter, createWebHashHistory } from 'vue-router'
import Layout from '@/layout/index.vue'

/**
 * 路由表（若依风格：Layout 做壳，业务页面做 children）
 * meta.title 用于面包屑 / 浏览器标题 / 侧边菜单
 */
export const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', hidden: true }
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '工作台', icon: 'Odometer' }
      },
      {
        path: 'erp/customer',
        name: 'Customer',
        component: () => import('@/views/erp/customer/index.vue'),
        meta: { title: '客户管理', icon: 'User' }
      },
      {
        path: 'erp/salesOrder',
        name: 'SalesOrder',
        component: () => import('@/views/erp/salesOrder/index.vue'),
        meta: { title: '销售订单', icon: 'Document' }
      },
      {
        path: 'erp/salesOrder/detail/:id',
        name: 'SalesOrderDetail',
        component: () => import('@/views/erp/salesOrder/detail.vue'),
        meta: { title: '订单详情', hidden: true }
      },
      {
        path: 'mes/workOrder',
        name: 'WorkOrder',
        component: () => import('@/views/mes/workOrder/index.vue'),
        meta: { title: '生产工单', icon: 'SetUp' }
      },
      {
        path: 'fi/arInvoice',
        name: 'ArInvoice',
        component: () => import('@/views/fi/arInvoice/index.vue'),
        meta: { title: '应收发票', icon: 'Money' }
      },
      {
        path: 'bi/analysis',
        name: 'BiAnalysis',
        component: () => import('@/views/bi/analysis/index.vue'),
        meta: { title: '经营分析', icon: 'DataLine' }
      }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/dashboard' }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

// 全局前置守卫
router.beforeEach((to, from, next) => {
  // TODO V13：路由守卫
  //   1) document.title = (to.meta.title ? to.meta.title + ' - ' : '') + 'ERP 练习台'
  //   2) 没有 token 且目标不是 /login → next('/login')
  //   3) 已有 token 还去 /login → next('/dashboard')
  //   4) 其余 next()
  // 现在直接放行，所以不登录也能进系统
  next()
})

export default router
