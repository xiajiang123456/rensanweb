<template>
  <div class="auth-wrap">
    <div class="auth-card">
      <h2>登录忍者教学库</h2>
      <div class="sub">登录后可使用点赞、进入后台管理等完整功能</div>

      <el-form :model="form" @submit.prevent="submit">
        <el-form-item>
          <el-input v-model="form.username" placeholder="账号" size="large">
            <template #prefix><el-icon><User /></el-icon></template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" type="password" placeholder="密码" size="large" show-password
                    @keyup.enter="submit">
            <template #prefix><el-icon><Lock /></el-icon></template>
          </el-input>
        </el-form-item>
        <el-button type="danger" size="large" style="width: 100%" :loading="loading" @click="submit">登录</el-button>
      </el-form>

      <div style="margin-top: 16px; text-align: center; font-size: 13px; color: var(--muted)">
        还没有账号？<router-link to="/register" style="color: var(--brand)">立即注册</router-link>
      </div>

      <div class="auth-tips">
        <b>演示账号</b><br />
        管理员：admin / admin123（可进入后台）<br />
        普通用户：demo / demo123
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import { authApi } from '../api'

const route = useRoute()
const router = useRouter()
const store = useUserStore()
const loading = ref(false)
const form = reactive({ username: '', password: '' })

async function submit() {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入账号和密码')
    return
  }
  loading.value = true
  try {
    const data = await authApi.login(form)
    store.setLogin(data)
    ElMessage.success('登录成功')
    const redirect = route.query.redirect
    router.push(redirect || (data.role === 'ADMIN' ? '/admin/dashboard' : '/'))
  } catch (e) { /* 请求层已提示 */ } finally {
    loading.value = false
  }
}
</script>
