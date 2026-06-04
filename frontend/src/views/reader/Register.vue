<template>
  <div class="auth-wrap">
    <el-card class="auth-card">
      <h2>读者注册</h2>
      <el-form :model="form" label-width="80px" @submit.prevent>
        <el-form-item label="用户名">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" />
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input v-model="form.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" placeholder="选填" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" placeholder="选填" />
        </el-form-item>
        <el-button type="primary" :loading="loading" style="width:100%" @click="onRegister">注册</el-button>
        <div class="tip">
          已有账号？<el-link type="primary" @click="$router.push('/reader/login')">去登录</el-link>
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

const router = useRouter()
const form = reactive({ username: '', password: '', role: 'READER', realName: '', phone: '', email: '' })
const loading = ref(false)

async function onRegister() {
  if (!form.username || !form.password) {
    ElMessage.warning('用户名和密码必填')
    return
  }
  loading.value = true
  try {
    await userApi.register(form)
    ElMessage.success('注册成功，请登录')
    router.push('/reader/login')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-wrap { min-height: 100vh; display: flex; align-items: center; justify-content: center; background: linear-gradient(135deg, #e7f0ff, #f3f6ff); }
.auth-card { width: 420px; padding: 12px; }
h2 { text-align: center; margin: 8px 0 20px; }
.tip { text-align: center; margin-top: 12px; color: #888; }
</style>
