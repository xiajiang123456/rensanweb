<template>
  <div>
    <h2 class="section-title">数据概览</h2>
    <el-row :gutter="16">
      <el-col :span="8" v-for="item in cards" :key="item.label">
        <div class="stat-card">
          <div style="font-size: 14px; color: var(--muted)">{{ item.label }}</div>
          <div class="stat-num">{{ item.value }}</div>
        </div>
      </el-col>
    </el-row>

    <div class="table-card" style="margin-top: 18px">
      <h3 style="margin: 0 0 14px; font-size: 16px">快速开始</h3>
      <ol style="line-height: 2; color: #4b5563; font-size: 14px; margin: 0; padding-left: 20px">
        <li>在「分类管理」中新增或调整视频分类（团本、无伤、试炼等）。</li>
        <li>在「视频管理」中录入视频：支持 B 站 iframe 嵌入地址与 mp4 直链。</li>
        <li>返回前台，按分类、难度、关卡/Boss 与关键词验证精准检索效果。</li>
        <li>确认本地功能无误后，使用项目根目录的 docker-compose.yml 迁移部署。</li>
      </ol>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { adminApi } from '../../api'

const stats = ref({ videoCount: 0, categoryCount: 0, userCount: 0 })
const cards = computed(() => [
  { label: '教学视频总数', value: stats.value.videoCount },
  { label: '视频分类数', value: stats.value.categoryCount },
  { label: '注册用户数', value: stats.value.userCount }
])

onMounted(async () => {
  try { stats.value = await adminApi.stats() } catch (e) { /* 忽略 */ }
})
</script>
