import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'

const routes = [
  {
    path: '/',
    name: 'home',
    component: () => import('../views/Home.vue'),
    meta: { title: '首页' }
  },
  {
    path: '/video/:id',
    name: 'video-detail',
    component: () => import('../views/VideoDetail.vue'),
    meta: { title: '视频详情' }
  },
  {
    path: '/login',
    name: 'login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'register',
    component: () => import('../views/Register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/admin',
    component: () => import('../views/admin/AdminLayout.vue'),
    redirect: '/admin/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'admin-dashboard',
        component: () => import('../views/admin/Dashboard.vue'),
        meta: { title: '概览', admin: true }
      },
      {
        path: 'videos',
        name: 'admin-videos',
        component: () => import('../views/admin/VideoManage.vue'),
        meta: { title: '视频管理', admin: true }
      },
      {
        path: 'categories',
        name: 'admin-categories',
        component: () => import('../views/admin/CategoryManage.vue'),
        meta: { title: '分类管理', admin: true }
      },
      {
        path: 'users',
        name: 'admin-users',
        component: () => import('../views/admin/UserManage.vue'),
        meta: { title: '用户管理', admin: true }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

router.beforeEach((to, from, next) => {
  const store = useUserStore()
  if (to.path.startsWith('/admin')) {
    if (!store.token) {
      return next({ path: '/login', query: { redirect: to.fullPath } })
    }
    if (store.role !== 'ADMIN') {
      ElMessage.warning('需要管理员权限')
      return next('/')
    }
  }
  if ((to.path === '/login' || to.path === '/register') && store.token) {
    return next('/')
  }
  next()
})

router.afterEach((to) => {
  document.title = to.meta.title ? `${to.meta.title} · 忍者教学库` : '忍者教学库'
})

export default router
