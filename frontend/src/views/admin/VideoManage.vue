<template>
  <div>
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="标题 / 关卡关键词" clearable style="width: 240px"
                @keyup.enter="load" />
      <el-select v-model="categoryId" clearable placeholder="全部分类" style="width: 160px">
        <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
      <el-button type="primary" @click="load">搜索</el-button>
      <el-button type="danger" @click="openAdd">+ 新增视频</el-button>
    </div>

    <div class="table-card">
      <el-table :data="rows" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="title" label="标题" min-width="230" show-overflow-tooltip />
        <el-table-column label="分类" width="120">
          <template #default="{ row }">{{ categoryName(row.categoryId) }}</template>
        </el-table-column>
        <el-table-column prop="bossName" label="关卡/Boss" width="120" />
        <el-table-column prop="difficulty" label="难度" width="90" />
        <el-table-column prop="viewCount" label="播放量" width="100" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '上架' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div style="display: flex; justify-content: flex-end; margin-top: 16px" v-if="total > 0">
        <el-pagination background layout="prev, pager, next" :total="total" :page-size="pageSize"
                       v-model:current-page="pageNum" @current-change="load" />
      </div>
    </div>

    <el-dialog v-model="dialog" :title="editing ? '编辑视频' : '新增视频'" width="700px" destroy-on-close>
      <el-form :model="form" label-width="90px">
        <el-form-item label="标题" required>
          <el-input v-model="form.title" placeholder="例如：雷王寺团本全流程教学" />
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="视频地址" required>
          <el-input v-model="form.videoUrl" placeholder="B站 player.html?bvid=... 或 https://...mp4" />
        </el-form-item>
        <el-form-item label="封面地址">
          <el-input v-model="form.coverUrl" placeholder="可留空，前台会用分类色块占位" />
        </el-form-item>
        <el-form-item label="分类" required>
          <el-select v-model="form.categoryId" style="width: 100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="关卡/Boss">
          <el-input v-model="form.bossName" placeholder="例如：血影、隼白，用于精准检索" />
        </el-form-item>
        <el-form-item label="难度">
          <el-select v-model="form.difficulty" style="width: 100%">
            <el-option v-for="d in difficulties" :key="d" :label="d" :value="d" />
          </el-select>
        </el-form-item>
        <el-form-item label="时长">
          <el-input v-model="form.duration" placeholder="例如 08:32" />
        </el-form-item>
        <el-form-item label="标签">
          <el-input v-model="form.tags" placeholder="多个标签用英文逗号分隔" />
        </el-form-item>
        <el-form-item label="上架">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="danger" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminApi, categoryApi } from '../../api'

const rows = ref([])
const categories = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const keyword = ref('')
const categoryId = ref(null)
const loading = ref(false)
const saving = ref(false)
const dialog = ref(false)
const editing = ref(false)
const difficulties = ['入门', '进阶', '高难']

const emptyForm = {
  id: null,
  title: '',
  description: '',
  videoUrl: '',
  coverUrl: '',
  categoryId: null,
  bossName: '',
  difficulty: '入门',
  duration: '',
  tags: '',
  status: 1
}
const form = reactive({ ...emptyForm })

function categoryName(id) {
  const c = categories.value.find((item) => item.id === id)
  return c ? c.name : '-'
}

async function load() {
  loading.value = true
  try {
    const data = await adminApi.videos({
      keyword: keyword.value || undefined,
      categoryId: categoryId.value || undefined,
      pageNum: pageNum.value,
      pageSize: pageSize.value
    })
    rows.value = data.records || []
    total.value = data.total || 0
  } catch (e) { /* 请求层已提示 */ } finally {
    loading.value = false
  }
}

function openAdd() {
  Object.assign(form, emptyForm)
  editing.value = false
  dialog.value = true
}

function openEdit(row) {
  Object.assign(form, row)
  editing.value = true
  dialog.value = true
}

async function save() {
  if (!form.title || !form.videoUrl || !form.categoryId) {
    ElMessage.warning('标题、视频地址、分类为必填项')
    return
  }
  saving.value = true
  try {
    const payload = { ...form }
    if (editing.value) {
      await adminApi.updateVideo(form.id, payload)
    } else {
      await adminApi.addVideo(payload)
    }
    ElMessage.success('保存成功')
    dialog.value = false
    load()
  } catch (e) { /* 请求层已提示 */ } finally {
    saving.value = false
  }
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确认删除「${row.title}」吗？`, '提示', { type: 'warning' })
    await adminApi.deleteVideo(row.id)
    ElMessage.success('删除成功')
    load()
  } catch (e) { /* 取消删除 */ }
}

onMounted(async () => {
  try { categories.value = await adminApi.categories() } catch (e) { /* 忽略 */ }
  load()
})
</script>
