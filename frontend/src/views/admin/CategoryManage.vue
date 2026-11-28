<template>
  <div>
    <div class="toolbar">
      <el-button type="danger" @click="openAdd">+ 新增分类</el-button>
      <span style="font-size: 13px; color: var(--muted)">排序值越小，前台展示越靠前</span>
    </div>

    <div class="table-card">
      <el-table :data="rows" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="图标" width="80">
          <template #default="{ row }"><span style="font-size: 22px">{{ row.icon }}</span></template>
        </el-table-column>
        <el-table-column prop="name" label="分类名称" width="160" />
        <el-table-column prop="description" label="描述" min-width="260" show-overflow-tooltip />
        <el-table-column prop="sort" label="排序" width="90" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialog" :title="editing ? '编辑分类' : '新增分类'" width="520px" destroy-on-close>
      <el-form :model="form" label-width="90px">
        <el-form-item label="分类名称" required>
          <el-input v-model="form.name" placeholder="例如：团本攻略" />
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="form.icon" placeholder="一个 emoji，例如 ⚔️" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" :max="999" />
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
import { adminApi } from '../../api'

const rows = ref([])
const loading = ref(false)
const saving = ref(false)
const dialog = ref(false)
const editing = ref(false)
const emptyForm = { id: null, name: '', icon: '', description: '', sort: 0 }
const form = reactive({ ...emptyForm })

async function load() {
  loading.value = true
  try {
    rows.value = await adminApi.categories()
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
  if (!form.name) {
    ElMessage.warning('请输入分类名称')
    return
  }
  saving.value = true
  try {
    if (editing.value) {
      await adminApi.updateCategory(form.id, { ...form })
    } else {
      await adminApi.addCategory({ ...form })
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
    await ElMessageBox.confirm(`确认删除分类「${row.name}」吗？该分类下的视频不会自动删除。`, '提示', { type: 'warning' })
    await adminApi.deleteCategory(row.id)
    ElMessage.success('删除成功')
    load()
  } catch (e) { /* 取消删除 */ }
}

onMounted(load)
</script>
