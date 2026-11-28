<template>
  <el-container class="admin-shell">
    <el-aside width="220px" class="admin-aside">
      <div class="admin-logo"><span style="font-size: 22px">🥷</span> 教学库后台</div>
      <el-menu class="admin-el-menu" :default-active="route.path" router
               background-color="#202634" text-color="#b9c0cc" active-text-color="#ffffff">
        <el-menu-item index="/admin/dashboard">
          <el-icon><HomeFilled /></el-icon><span>数据概览</span>
        </el-menu-item>
        <el-menu-item index="/admin/videos">
          <el-icon><VideoCamera /></el-icon><span>视频管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/categories">
          <el-icon><Folder /></el-icon><span>分类管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/users">
          <el-icon><User /></el-icon><span>用户管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="admin-header">
        <div style="font-size: 14px; color: #6b7280">
          当前位置：{{ route.meta.title || '后台管理' }}
        </div>
        <div style="display: flex; align-items: center; gap: 10px">
          <span style="font-size: 13px; color: var(--muted)">{{ store.nickname || store.username }}</span>
          <el-button size="small" @click="router.push('/')">返回前台</el-button>
          <el-button size="small" type="danger" @click="logout">退出</el-button>
        </div>
      </el-header>
      <el-main class="admin-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import { useUserStore } from '../../stores/user'
import { authApi } from '../../api'

const route = useRoute()
const router = useRouter()
const store = useUserStore()

async function logout() {
  try { await authApi.logout() } catch (e) { /* 忽略 */ }
  store.logout()
  ElMessage.success('已退出登录')
  router.push('/login')
}
</script>
