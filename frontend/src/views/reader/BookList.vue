<template>
  <div>
    <el-alert v-if="notice" :title="notice" type="info" :closable="false" show-icon style="margin-bottom:16px" />

    <div class="toolbar">
      <el-input v-model="keyword" placeholder="按书名 / 作者 / ISBN 搜索" clearable style="width:320px" @keyup.enter="load">
        <template #append>
          <el-button :icon="Search" @click="load" />
        </template>
      </el-input>
    </div>

    <el-row :gutter="16">
      <el-col v-for="b in list" :key="b.id" :span="6" style="margin-bottom:16px">
        <el-card shadow="hover" class="book-card">
          <el-image :src="b.coverUrl || placeholder" fit="cover" class="cover">
            <template #error>
              <div class="cover-fallback"><el-icon><Picture /></el-icon></div>
            </template>
          </el-image>
          <div class="title" :title="b.title">{{ b.title }}</div>
          <div class="meta">{{ b.author }} · {{ b.publisher }}</div>
          <div class="row">
            <el-tag size="small">{{ b.category }}</el-tag>
            <span class="price">￥{{ b.price }}</span>
          </div>
          <div class="row">
            <span :class="['stock', b.stock > 0 ? '' : 'out']">库存：{{ b.stock }}</span>
            <el-button type="primary" size="small" :disabled="b.stock <= 0" @click="borrow(b)">借阅</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-empty v-if="!list.length" description="暂无图书" />

    <el-pagination
      v-if="total > 0"
      background
      layout="prev, pager, next, total"
      :total="total"
      :page-size="size"
      :current-page="current"
      @current-change="(p) => { current = p; load() }"
      style="justify-content:center;margin-top:16px"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search, Picture } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { bookApi, borrowApi } from '../../api'
import { getUser } from '../../auth'

const router = useRouter()
const list = ref([])
const total = ref(0)
const current = ref(1)
const size = ref(8)
const keyword = ref('')
const notice = ref('')
const placeholder = 'data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" width="160" height="200"><rect width="100%" height="100%" fill="%23eef2ff"/></svg>'

async function load() {
  const { data } = await bookApi.page({ current: current.value, size: size.value, keyword: keyword.value })
  list.value = data.records || []
  total.value = data.total || 0
}

async function loadNotice() {
  try {
    const { data } = await bookApi.notice()
    notice.value = data.notice
  } catch (e) { /* 忽略 */ }
}

async function borrow(book) {
  const user = getUser()
  if (!user) {
    ElMessage.warning('请先登录读者账号')
    router.push('/reader/login')
    return
  }
  await ElMessageBox.confirm(`确认借阅《${book.title}》吗？`, '借阅确认', { type: 'info' })
  await borrowApi.borrow({ userId: user.id, bookId: book.id })
  ElMessage.success('借阅成功')
  load()
}

onMounted(() => { load(); loadNotice() })
</script>

<style scoped>
.toolbar { margin-bottom: 16px; }
.book-card { height: 100%; }
.cover { width: 100%; height: 180px; border-radius: 6px; background: #eef2ff; }
.cover-fallback { width: 100%; height: 180px; display: flex; align-items: center; justify-content: center; color: #c0c4cc; font-size: 40px; background: #eef2ff; }
.title { font-weight: 600; margin: 8px 0 4px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.meta { color: #909399; font-size: 12px; margin-bottom: 8px; }
.row { display: flex; align-items: center; justify-content: space-between; margin-top: 6px; }
.price { color: #f56c6c; font-weight: 600; }
.stock { font-size: 13px; color: #67c23a; }
.stock.out { color: #f56c6c; }
</style>
