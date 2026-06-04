<template>
  <el-container class="layout">
    <el-header class="header">
      <div class="brand">
        <el-icon><Reading /></el-icon>
        <span>图书管理系统 · 读者端</span>
      </div>
      <el-menu mode="horizontal" :router="true" :default-active="$route.path" class="nav" background-color="transparent" text-color="#fff" active-text-color="#ffd04b">
        <el-menu-item index="/reader/books">图书浏览</el-menu-item>
        <el-menu-item index="/reader/my">我的借阅</el-menu-item>
      </el-menu>
      <div class="user">
        <template v-if="user">
          <span>你好，{{ user.realName || user.username }}</span>
          <el-button link type="warning" @click="logout">退出</el-button>
        </template>
        <template v-else>
          <el-button type="primary" plain size="small" @click="$router.push('/reader/login')">登录</el-button>
          <el-button size="small" @click="$router.push('/reader/register')">注册</el-button>
        </template>
        <el-divider direction="vertical" />
        <el-button link @click="$router.push('/admin/login')">管理端</el-button>
      </div>
    </el-header>
    <el-main>
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { getUser, clearSession } from '../auth'

const router = useRouter()
const user = ref(getUser())

function logout() {
  clearSession()
  user.value = null
  router.push('/reader/login')
}
</script>

<style scoped>
.layout { min-height: 100vh; }
.header {
  display: flex; align-items: center; gap: 24px;
  background: linear-gradient(90deg, #3b5bdb, #5c7cfa); color: #fff;
}
.brand { font-size: 18px; font-weight: 600; display: flex; align-items: center; gap: 8px; white-space: nowrap; }
.nav { flex: 1; border-bottom: none; }
.user { display: flex; align-items: center; gap: 8px; color: #fff; }
</style>
