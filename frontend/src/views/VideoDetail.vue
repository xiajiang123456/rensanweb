<template>
  <div>
    <header class="site-header">
      <div class="inner">
        <router-link to="/" class="logo"><span class="logo-mark">忍</span> 忍者教学库</router-link>
        <nav class="nav-links">
          <router-link to="/">首页</router-link>
          <router-link to="/">全部教学</router-link>
        </nav>
        <div class="header-right">
          <template v-if="store.token">
            <el-button size="small" @click="router.push('/')">{{ store.nickname }}</el-button>
          </template>
          <template v-else>
            <el-button size="small" @click="router.push('/login')">登录</el-button>
          </template>
        </div>
      </div>
    </header>

    <main class="page-container section">
      <el-breadcrumb separator="/" style="margin-bottom: 16px">
        <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item>{{ categoryName }}</el-breadcrumb-item>
        <el-breadcrumb-item>{{ video?.title || '视频详情' }}</el-breadcrumb-item>
      </el-breadcrumb>

      <div class="detail-layout">
        <div>
          <div class="player-box">
            <iframe v-if="isBili" :src="playerSrc" scrolling="no" frameborder="0"
                    allowfullscreen="true" allowtransparency="true" allow="autoplay"></iframe>
            <video v-else-if="isMp4" :src="video.videoUrl" controls></video>
            <div class="player-placeholder" v-else>
              <div>
                <div style="font-size: 48px; margin-bottom: 12px">🎬</div>
                <div>该视频未配置可嵌入地址</div>
                <el-button style="margin-top: 14px" type="danger" size="small"
                           @click="openOriginal">打开原视频</el-button>
              </div>
            </div>
          </div>

          <div class="detail-info">
            <h1>{{ video?.title }}</h1>
            <div class="video-meta" style="margin-bottom: 16px">
              <el-tag type="danger" effect="light">{{ video?.difficulty || '入门' }}</el-tag>
              <el-tag effect="plain">{{ video?.bossName || '通用' }}</el-tag>
              <el-tag v-for="tag in tagList" :key="tag" effect="plain" type="info">{{ tag }}</el-tag>
            </div>
            <div class="video-stats" style="font-size: 13px; margin-bottom: 16px">
              <span>▶ {{ formatNum(video?.viewCount) }} 次播放</span>
              <span>♥ {{ formatNum(video?.likeCount) }} 点赞</span>
              <span v-if="video?.duration">⏱ {{ video.duration }}</span>
              <span v-if="video?.createTime">📅 {{ formatDate(video.createTime) }}</span>
            </div>
            <p class="detail-desc">{{ video?.description || '暂无简介' }}</p>
            <div style="margin-top: 20px">
              <el-button type="danger" @click="doLike">👍 点赞教学</el-button>
              <el-button @click="router.push('/')">返回列表</el-button>
            </div>
          </div>
        </div>

        <aside>
          <div class="side-card">
            <h3 style="margin: 0 0 10px; font-size: 15px">同类教学推荐</h3>
            <div v-for="item in related" :key="item.id" class="side-item" @click="router.push(`/video/${item.id}`)">
              <div class="thumb" :class="'c' + (item.categoryId % 5)" :style="thumbStyle(item.categoryId)">
                {{ categoryIcon(item.categoryId) }}
              </div>
              <div class="t">{{ item.title }}</div>
            </div>
            <div v-if="related.length === 0" style="color: var(--muted); font-size: 13px">暂无同类推荐</div>
          </div>
          <div class="side-card">
            <h3 style="margin: 0 0 10px; font-size: 15px">小提示</h3>
            <p style="font-size: 13px; color: var(--muted); line-height: 1.8; margin: 0">
              BV 号为演示占位数据，可在后台「视频管理」中替换为自己的真实视频地址，支持 B 站 iframe 与 mp4 直链。
            </p>
          </div>
        </aside>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import { videoApi, categoryApi } from '../api'

const route = useRoute()
const router = useRouter()
const store = useUserStore()
const video = ref(null)
const related = ref([])
const categories = ref([])

const isBili = computed(() => !!video.value?.videoUrl && video.value.videoUrl.includes('bilibili.com'))
const isMp4 = computed(() => /\.(mp4|webm|ogg)(\?|$)/i.test(video.value?.videoUrl || ''))
const playerSrc = computed(() => {
  const url = video.value?.videoUrl || ''
  if (!url) return ''
  return url + (url.includes('?') ? '&' : '?') + 'autoplay=0'
})
const tagList = computed(() => (video.value?.tags || '').split(',').map((s) => s.trim()).filter(Boolean))
const categoryName = computed(() => {
  const c = categories.value.find((item) => item.id === video.value?.categoryId)
  return c ? c.name : '教学视频'
})

function categoryIcon(id) {
  const c = categories.value.find((item) => item.id === id)
  return c ? c.icon : '🥷'
}

function thumbStyle(id) {
  return { background: ['linear-gradient(135deg,#36445e,#8b2d2d)', 'linear-gradient(135deg,#2f4858,#16697a)', 'linear-gradient(135deg,#5b3a29,#b45309)', 'linear-gradient(135deg,#3f3c5c,#6d28d9)', 'linear-gradient(135deg,#2f513f,#15803d)'][id % 5] }
}

function formatNum(n) {
  if (n === null || n === undefined) return '0'
  return n >= 10000 ? `${(n / 10000).toFixed(1)}万` : String(n)
}

function formatDate(value) {
  return String(value || '').replace('T', ' ').slice(0, 16)
}

async function load() {
  const id = route.params.id
  try {
    video.value = await videoApi.detail(id)
    const data = await videoApi.list({ categoryId: video.value.categoryId, pageSize: 6 })
    related.value = (data.records || []).filter((v) => v.id !== video.value.id).slice(0, 5)
  } catch (e) {
    video.value = null
  }
}

function openOriginal() {
  if (video.value?.videoUrl) {
    window.open(video.value.videoUrl, '_blank', 'noopener')
  }
}

async function doLike() {
  if (!store.token) {
    ElMessage.warning('请先登录后再点赞')
    router.push('/login')
    return
  }
  try {
    await videoApi.like(video.value.id)
    video.value.likeCount = (video.value.likeCount || 0) + 1
    ElMessage.success('感谢点赞！')
  } catch (e) { /* 请求层已提示 */ }
}

onMounted(async () => {
  try { categories.value = await categoryApi.list() } catch (e) { /* 忽略 */ }
  load()
})
</script>
