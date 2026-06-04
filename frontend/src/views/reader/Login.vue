<template>
  <div class="auth-wrap">
    <el-card class="auth-card">
      <h2>读者登录</h2>
      <el-form :model="form" label-width="70px" @submit.prevent>
        <el-form-item label="用户名">
          <el-input v-model="form.username" placeholder="请输入用户名（演示：reader）" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password placeholder="演示密码：123456" />
        </el-form-item>
        <el-button type="primary" :loading="loading" style="width:100%" @click="onLogin">登录</el-button>
        <div class="tip">
          还没有账号？<el-link type="primary" @click="$router.push('/reader/register')">立即注册</el-link>
        </div>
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
const form = reactive({ username: 'reader', password: '123456' })
const loading = ref(false)

async function onLogin() {
  loading.value = true
  try {
    const { data } = await userApi.login(form)
    setSession(data)
    ElMessage.success('登录成功')
    router.push('/reader/books')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-wrap { min-height: 100vh; display: flex; align-items: center; justify-content: center; background: linear-gradient(135deg, #e7f0ff, #f3f6ff); }
.auth-card { width: 380px; padding: 12px; }
h2 { text-align: center; margin: 8px 0 20px; }
.tip { text-align: center; margin-top: 12px; color: #888; }
</style>
