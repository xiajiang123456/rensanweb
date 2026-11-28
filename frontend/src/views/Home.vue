<template>
  <div>
    <header class="site-header">
      <div class="inner">
        <router-link to="/" class="logo">
          <span class="logo-mark">忍</span> 忍者教学库
        </router-link>
        <nav class="nav-links">
          <router-link to="/">首页</router-link>
          <a href="#all-videos">全部教学</a>
          <a href="#hot-videos">热门推荐</a>
        </nav>
        <div class="header-right">
          <template v-if="store.token">
            <el-dropdown @command="onCommand">
              <span class="el-dropdown-link" style="cursor: pointer; font-size: 14px">
                {{ store.nickname || store.username }}
                <el-icon style="vertical-align: middle"><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="admin" v-if="store.isAdmin()">后台管理</el-dropdown-item>
                  <el-dropdown-item command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button size="small" @click="router.push('/login')">登录</el-button>
            <el-button size="small" type="danger" @click="router.push('/register')">注册</el-button>
          </template>
        </div>
      </div>
    </header>

    <section class="hero">
      <div class="page-container">
        <h1>忍者必须死3 · 视频教学库</h1>
        <p>团本速通、无伤挑战、试炼塔、竞技场——按分类、关卡/Boss、难度精准检索，找到你真正需要的那一期教学。</p>
        <div class="hero-chips">
          <span class="hero-chip" v-for="c in categories" :key="c.id" @click="pickCategory(c.id)">
            {{ c.icon }} {{ c.name }}
          </span>
        </div>
      </div>
    </section>

    <main class="page-container">
      <section class="section" id="hot-videos" v-if="hotVideos.length">
        <h2 class="section-title">热门推荐</h2>
        <div class="hot-grid">
          <div class="hot-card" v-for="v in hotVideos" :key="v.id" @click="goDetail(v.id)">
            <div class="video-cover c0">{{ categoryIcon(v.categoryId) }}</div>
            <div class="hot-body">
              <div class="hot-title">{{ v.title }}</div>
              <div class="video-stats" style="margin-top: 6px">
                <span>▶ {{ formatNum(v.viewCount) }}</span>
              </div>
            </div>
          </div>
        </div>
      </section>

      <section class="section" id="all-videos">
        <h2 class="section-title">全部教学</h2>
        <div class="filter-bar">
          <div class="filter-row">
            <span class="filter-label">分类</span>
            <div class="cat-pills">
              <button class="cat-pill" :class="{ active: query.categoryId === null }" @click="pickCategory(null)">全部</button>
              <button class="cat-pill" v-for="c in categories" :key="c.id"
                      :class="{ active: query.categoryId === c.id }" @click="pickCategory(c.id)">
                {{ c.icon }} {{ c.name }}
              </button>
            </div>
          </div>
          <div class="filter-row">
            <span class="filter-label">精准找</span>
            <el-input v-model="query.keyword" placeholder="标题 / 简介 / 标签关键词" clearable style="width: 250px" @keyup.enter="reload" />
            <el-select v-model="query.difficulty" placeholder="难度" clearable style="width: 125px">
              <el-option v-for="d in difficulties" :key="d" :label="d" :value="d" />
            </el-select>
            <el-input v-model="query.bossName" placeholder="关卡 / Boss 名" clearable style="width: 180px" @keyup.enter="reload" />
            <el-button type="danger" @click="reload">搜索</el-button>
            <el-button @click="reset">重置</el-button>
          </div>
        </div>

        <div style="margin: 14px 0; color: var(--muted); font-size: 13px">
          共找到 <b style="color: var(--brand)">{{ total }}</b> 个教学视频
        </div>

        <div class="video-grid" v-loading="loading">
          <div class="video-card" v-for="v in videos" :key="v.id" @click="goDetail(v.id)">
            <div class="video-cover" :class="'c' + (v.categoryId % 5)">
              {{ categoryIcon(v.categoryId) }}
              <span class="cover-duration">{{ v.duration || '--:--' }}</span>
            </div>
            <div class="video-body">
              <div class="video-title">{{ v.title }}</div>
              <div class="video-meta">
                <el-tag size="small" type="danger" effect="light">{{ v.difficulty || '入门' }}</el-tag>
                <el-tag size="small" effect="plain">{{ v.bossName || '通用' }}</el-tag>
              </div>
              <div class="video-stats">
                <span>▶ {{ formatNum(v.viewCount) }}</span>
                <span>♥ {{ formatNum(v.likeCount) }}</span>
              </div>
            </div>
          </div>
        </div>

        <div v-if="!loading && videos.length === 0" class="empty-box">
          没有找到匹配的视频，试试调整筛选条件
        </div>

        <div style="display: flex; justify-content: center; margin-top: 22px" v-if="total > 0">
          <el-pagination background layout="prev, pager, next" :total="total"
                         :page-size="query.pageSize" v-model:current-page="query.pageNum"
                         @current-change="load" />
        </div>
      </section>
    </main>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import { videoApi, categoryApi, authApi } from '../api'

const router = useRouter()
const store = useUserStore()
const categories = ref([])
const videos = ref([])
const hotVideos = ref([])
const total = ref(0)
const loading = ref(false)
const difficulties = ['入门', '进阶', '高难']

const query = reactive({
  keyword: '',
  categoryId: null,
  difficulty: '',
  bossName: '',
  pageNum: 1,
  pageSize: 12
})

async function loadCategories() {
  try {
    categories.value = await categoryApi.list()
  } catch (e) { /* 请求层已提示 */ }
}

async function loadHot() {
  try {
    hotVideos.value = await videoApi.hot()
  } catch (e) { /* 忽略 */ }
}

async function load() {
  loading.value = true
  try {
    const params = {
      keyword: query.keyword || undefined,
      categoryId: query.categoryId || undefined,
      difficulty: query.difficulty || undefined,
      bossName: query.bossName || undefined,
      pageNum: query.pageNum,
      pageSize: query.pageSize
    }
    const data = await videoApi.list(params)
    videos.value = data.records || []
    total.value = data.total || 0
  } catch (e) {
    videos.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function reload() {
  query.pageNum = 1
  load()
}

function reset() {
  query.keyword = ''
  query.categoryId = null
  query.difficulty = ''
  query.bossName = ''
  reload()
}

function pickCategory(id) {
  query.categoryId = id
  reload()
  document.getElementById('all-videos')?.scrollIntoView({ behavior: 'smooth' })
}

function goDetail(id) {
  router.push(`/video/${id}`)
}

function categoryIcon(id) {
  const c = categories.value.find((item) => item.id === id)
  return c ? c.icon : '🥷'
}

function formatNum(n) {
  if (n === null || n === undefined) return '0'
  return n >= 10000 ? `${(n / 10000).toFixed(1)}万` : String(n)
}

async function onCommand(command) {
  if (command === 'admin') {
    router.push('/admin/dashboard')
  } else if (command === 'logout') {
    try { await authApi.logout() } catch (e) { /* 忽略 */ }
    store.logout()
    ElMessage.success('已退出登录')
    router.push('/')
  }
}

onMounted(() => {
  loadCategories()
  loadHot()
  load()
})
</script>
