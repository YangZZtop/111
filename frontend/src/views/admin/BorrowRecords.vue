<template>
  <div>
    <h3>借阅记录</h3>
    <el-table :data="list" border stripe v-loading="loading">
      <el-table-column prop="id" label="编号" width="70" />
      <el-table-column prop="userId" label="读者ID" width="90" />
      <el-table-column prop="bookId" label="图书ID" width="90" />
      <el-table-column prop="bookTitle" label="书名" min-width="180" />
      <el-table-column label="状态" width="110">
        <template #default="{ row }">
          <el-tag :type="row.status === 'BORROWED' ? 'warning' : 'success'">
            {{ row.status === 'BORROWED' ? '借阅中' : '已归还' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="borrowTime" label="借阅时间" width="190" />
      <el-table-column prop="dueTime" label="应还时间" width="190" />
      <el-table-column prop="returnTime" label="归还时间" width="190" />
    </el-table>
    <el-pagination
      v-if="total > 0"
      background
      layout="prev, pager, next, total"
      :total="total" :page-size="size" :current-page="current"
      @current-change="(p) => { current = p; load() }"
      style="justify-content:center;margin-top:16px"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { borrowApi } from '../../api'

const list = ref([])
const total = ref(0)
const current = ref(1)
const size = ref(10)
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    const { data } = await borrowApi.page({ current: current.value, size: size.value })
    list.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>
