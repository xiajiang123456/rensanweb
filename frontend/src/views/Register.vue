<template>
  <div class="auth-wrap">
    <div class="auth-card">
      <h2>注册新账号</h2>
      <div class="sub">注册后即可点赞教学视频，管理员账号请直接使用内置账号</div>

      <el-form :model="form" @submit.prevent="submit">
        <el-form-item>
          <el-input v-model="form.username" placeholder="账号（至少 3 个字符）" size="large">
            <template #prefix><el-icon><User /></el-icon></template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.nickname" placeholder="昵称（选填）" size="large">
            <template #prefix><el-icon><EditPen /></el-icon></template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" type="password" placeholder="密码（至少 6 位）" size="large" show-password>
            <template #prefix><el-icon><Lock /></el-icon></template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.confirm" type="password" placeholder="确认密码" size="large" show-password
                    @keyup.enter="submit">
            <template #prefix><el-icon><Lock /></el-icon></template>
          </el-input>
        </el-form-item>
        <el-button type="danger" size="large" style="width: 100%" :loading="loading" @click="submit">注册</el-button>
      </el-form>

      <div style="margin-top: 16px; text-align: center; font-size: 13px; color: var(--muted)">
        已有账号？<router-link to="/login" style="color: var(--brand)">返回登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authApi } from '../api'

const router = useRouter()
const loading = ref(false)
const form = reactive({ username: '', nickname: '', password: '', confirm: '' })

async function submit() {
  if (!form.username || form.username.length < 3) {
    ElMessage.warning('账号至少需要 3 个字符')
    return
  }
  if (!form.password || form.password.length < 6) {
    ElMessage.warning('密码至少需要 6 位')
    return
  }
  if (form.password !== form.confirm) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }
  loading.value = true
  try {
    await authApi.register({ username: form.username, password: form.password, nickname: form.nickname })
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (e) { /* 请求层已提示 */ } finally {
    loading.value = false
  }
}
</script>
