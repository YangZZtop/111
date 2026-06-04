<template>
  <div class="auth-wrap">
    <el-card class="auth-card">
      <h2>管理员登录</h2>
      <el-form :model="form" label-width="70px" @submit.prevent>
        <el-form-item label="用户名">
          <el-input v-model="form.username" placeholder="演示：admin" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password placeholder="演示密码：123456" />
        </el-form-item>
        <el-button type="primary" :loading="loading" style="width:100%" @click="onLogin">登录</el-button>
        <div class="tip"><el-link @click="$router.push('/reader/books')">返回读者端</el-link></div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { userApi } from '../../api'
import { setSession } from '../../auth'

const router = useRouter()
const form = reactive({ username: 'admin', password: '123456' })
const loading = ref(false)

async function onLogin() {
  loading.value = true
  try {
    const { data } = await userApi.login(form)
    if (data.role !== 'ADMIN') {
      ElMessage.error('该账号不是管理员')
      return
    }
    setSession(data)
    ElMessage.success('登录成功')
    router.push('/admin/books')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-wrap { min-height: 100vh; display: flex; align-items: center; justify-content: center; background: linear-gradient(135deg, #1f2d3d, #34495e); }
.auth-card { width: 380px; padding: 12px; }
h2 { text-align: center; margin: 8px 0 20px; }
.tip { text-align: center; margin-top: 12px; }
</style>
