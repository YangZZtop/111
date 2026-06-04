<template>
  <div>
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="搜索书名 / 作者 / ISBN" clearable style="width:300px" @keyup.enter="load">
        <template #append><el-button :icon="Search" @click="load" /></template>
      </el-input>
      <el-button type="primary" :icon="Plus" @click="openDialog()">新增图书</el-button>
    </div>

    <el-table :data="list" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column label="封面" width="80">
        <template #default="{ row }">
          <el-image v-if="row.coverUrl" :src="row.coverUrl" fit="cover" style="width:46px;height:60px;border-radius:4px" />
          <span v-else style="color:#c0c4cc">无</span>
        </template>
      </el-table-column>
      <el-table-column prop="title" label="书名" min-width="160" />
      <el-table-column prop="author" label="作者" width="120" />
      <el-table-column prop="isbn" label="ISBN" width="150" />
      <el-table-column prop="category" label="分类" width="100" />
      <el-table-column prop="price" label="价格" width="90" />
      <el-table-column prop="stock" label="库存" width="80" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      v-if="total > 0"
      background
      layout="prev, pager, next, total"
      :total="total" :page-size="size" :current-page="current"
      @current-change="(p) => { current = p; load() }"
      style="justify-content:center;margin-top:16px"
    />

    <el-dialog v-model="dialog" :title="form.id ? '编辑图书' : '新增图书'" width="560px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="书名"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="作者"><el-input v-model="form.author" /></el-form-item>
        <el-form-item label="ISBN"><el-input v-model="form.isbn" /></el-form-item>
        <el-form-item label="出版社"><el-input v-model="form.publisher" /></el-form-item>
        <el-form-item label="分类"><el-input v-model="form.category" /></el-form-item>
        <el-form-item label="价格"><el-input-number v-model="form.price" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="库存"><el-input-number v-model="form.stock" :min="0" /></el-form-item>
        <el-form-item label="封面">
          <el-upload
            :show-file-list="false"
            :http-request="uploadCover"
            accept="image/*"
          >
            <el-button :icon="Upload">上传封面到 MinIO</el-button>
          </el-upload>
          <el-image v-if="form.coverUrl" :src="form.coverUrl" fit="cover" style="width:60px;height:80px;margin-left:12px;border-radius:4px" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Search, Plus, Upload } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { bookApi, fileApi } from '../../api'

const list = ref([])
const total = ref(0)
const current = ref(1)
const size = ref(10)
const keyword = ref('')
const loading = ref(false)
const dialog = ref(false)
const saving = ref(false)
const form = reactive({ id: null, title: '', author: '', isbn: '', publisher: '', category: '', price: 0, stock: 0, coverUrl: '' })

async function load() {
  loading.value = true
  try {
    const { data } = await bookApi.page({ current: current.value, size: size.value, keyword: keyword.value })
    list.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  Object.assign(form, { id: null, title: '', author: '', isbn: '', publisher: '', category: '', price: 0, stock: 0, coverUrl: '' })
  if (row) Object.assign(form, row)
  dialog.value = true
}

async function uploadCover(option) {
  const fd = new FormData()
  fd.append('file', option.file)
  const { data } = await fileApi.upload(fd)
  form.coverUrl = data.url
  ElMessage.success('封面上传成功')
}

async function save() {
  saving.value = true
  try {
    await bookApi.save({ ...form })
    ElMessage.success('保存成功')
    dialog.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  await ElMessageBox.confirm(`确认删除《${row.title}》吗？`, '删除确认', { type: 'warning' })
  await bookApi.remove(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(load)
</script>

<style scoped>
.toolbar { display: flex; justify-content: space-between; margin-bottom: 16px; }
</style>
