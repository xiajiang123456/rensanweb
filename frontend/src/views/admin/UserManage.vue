<template>
  <div>
    <div class="toolbar">
      <span style="font-size: 13px; color: var(--muted)">
        管理员账号不可删除；普通用户可在前台自行注册。
      </span>
    </div>
    <div class="table-card">
      <el-table :data="rows" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="账号" width="160" />
        <el-table-column prop="nickname" label="昵称" width="160" />
        <el-table-column label="角色" width="120">
          <template #default="{ row }">
            <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'info'" size="small">
              {{ row.role === 'ADMIN' ? '管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="注册时间" min-width="180">
          <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.role !== 'ADMIN'" link type="danger" @click="remove(row)">删除</el-button>
            <span v-else style="color: #9ca3af; font-size: 13px">-</span>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminApi } from '../../api'

const rows = ref([])
const loading = ref(false)

function formatDate(value) {
  return String(value || '').replace('T', ' ').slice(0, 19)
}

async function load() {
  loading.value = true
  try {
    rows.value = await adminApi.users()
  } catch (e) { /* 请求层已提示 */ } finally {
    loading.value = false
  }
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确认删除用户「${row.username}」吗？`, '提示', { type: 'warning' })
    await adminApi.deleteUser(row.id)
    ElMessage.success('删除成功')
    load()
  } catch (e) { /* 取消删除 */ }
}

onMounted(load)
</script>
