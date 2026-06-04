<template>
  <div>
    <h3>我的借阅记录</h3>
    <el-table :data="list" border stripe v-loading="loading">
      <el-table-column prop="id" label="编号" width="70" />
      <el-table-column prop="bookTitle" label="书名" min-width="200" />
      <el-table-column label="状态" width="110">
        <template #default="{ row }">
          <el-tag :type="row.status === 'BORROWED' ? 'warning' : 'success'">
            {{ row.status === 'BORROWED' ? '借阅中' : '已归还' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="borrowTime" label="借阅时间" width="200" />
      <el-table-column prop="dueTime" label="应还时间" width="200" />
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="{ row }">
          <el-button v-if="row.status === 'BORROWED'" type="success" size="small" @click="doReturn(row)">归还</el-button>
        </template>
      </el-table-column>
    </el-table>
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { borrowApi } from '../../api'
import { getUser } from '../../auth'

const list = ref([])
const total = ref(0)
const current = ref(1)
const size = ref(10)
const loading = ref(false)

async function load() {
  const user = getUser()
  loading.value = true
  try {
    const { data } = await borrowApi.page({ userId: user.id, current: current.value, size: size.value })
    list.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

async function doReturn(row) {
  await ElMessageBox.confirm(`确认归还《${row.bookTitle}》吗？`, '归还确认', { type: 'info' })
  await borrowApi.returnBook(row.id)
  ElMessage.success('归还成功')
  load()
}

onMounted(load)
</script>
