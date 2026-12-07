import { createRouter, createWebHashHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import(/* webpackChunkName: "login" */ '@/views/login/LoginView.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: () => import(/* webpackChunkName: "layout" */ '@/layouts/MainLayout.vue'),
    redirect: '/dashboard',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import(/* webpackChunkName: "dashboard" */ '@/views/dashboard/DashboardView.vue'),
        meta: { title: '工作台', icon: 'Odometer' }
      },
      {
        path: 'material',
        name: 'MaterialList',
        component: () => import(/* webpackChunkName: "material" */ '@/views/material/MaterialListView.vue'),
        meta: { title: '物资管理', icon: 'Box' }
      },
      {
        path: 'material/add',
        name: 'MaterialAdd',
        component: () => import(/* webpackChunkName: "material" */ '@/views/material/MaterialFormView.vue'),
        meta: { title: '新增物资', hidden: true }
      },
      {
        path: 'material/:id/edit',
        name: 'MaterialEdit',
        component: () => import(/* webpackChunkName: "material" */ '@/views/material/MaterialFormView.vue'),
        meta: { title: '编辑物资', hidden: true }
      },
      {
        path: 'inbound',
        name: 'InboundList',
        component: () => import(/* webpackChunkName: "inbound" */ '@/views/inbound/InboundListView.vue'),
        meta: { title: '入库管理', icon: 'Download' }
      },
      {
        path: 'inbound/add',
        name: 'InboundAdd',
        component: () => import(/* webpackChunkName: "inbound" */ '@/views/inbound/InboundFormView.vue'),
        meta: { title: '新增入库', hidden: true }
      },
      {
        path: 'outbound',
        name: 'OutboundList',
        component: () => import(/* webpackChunkName: "outbound" */ '@/views/outbound/OutboundListView.vue'),
        meta: { title: '出库管理', icon: 'Upload' }
      },
      {
        path: 'outbound/add',
        name: 'OutboundAdd',
        component: () => import(/* webpackChunkName: "outbound" */ '@/views/outbound/OutboundFormView.vue'),
        meta: { title: '新增出库', hidden: true }
      },
      {
        path: 'reports',
        name: 'Reports',
        component: () => import(/* webpackChunkName: "reports" */ '@/views/reports/ReportsView.vue'),
        meta: { title: '统计报表', icon: 'DataAnalysis' }
      },
      {
        path: 'user',
        name: 'UserList',
        component: () => import(/* webpackChunkName: "user" */ '@/views/user/UserListView.vue'),
        meta: { title: '用户管理', icon: 'User', roles: ['admin'] }
      },
      {
        path: 'user/add',
        name: 'UserAdd',
        component: () => import(/* webpackChunkName: "user" */ '@/views/user/UserFormView.vue'),
        meta: { title: '新增用户', hidden: true, roles: ['admin'] }
      },
      {
        path: 'user/:id/edit',
        name: 'UserEdit',
        component: () => import(/* webpackChunkName: "user" */ '@/views/user/UserFormView.vue'),
        meta: { title: '编辑用户', hidden: true, roles: ['admin'] }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/dashboard'
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

router.beforeEach(async (to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} · 物资库存储管理系统` : '物资库存储管理系统'

  const userStore = useUserStore()
  const token = localStorage.getItem('wz_token')

  if (to.meta.requiresAuth && !token) {
    next({ path: '/login' })
    return
  }

  if (token && to.path === '/login') {
    next({ path: '/dashboard' })
    return
  }

  // 角色权限校验：刷新页面后先恢复用户信息，避免鉴权时序漏洞
  if (to.meta.roles) {
    if (!userStore.userInfo) {
      await userStore.fetchUser()
    }
    if (!userStore.userInfo || !to.meta.roles.includes(userStore.userInfo.role)) {
      ElMessage.error('无权访问该页面')
      next({ path: '/dashboard' })
      return
    }
  }

  next()
})

export default router
