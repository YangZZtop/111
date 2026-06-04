<template>
  <el-container class="layout">
    <el-aside width="210px" class="aside">
      <div class="logo">
        <el-icon><Management /></el-icon>
        <span>图书管理后台</span>
      </div>
      <el-menu :router="true" :default-active="$route.path" background-color="#1f2d3d" text-color="#c0ccda" active-text-color="#ffd04b">
        <el-menu-item index="/admin/books">
          <el-icon><Notebook /></el-icon><span>图书管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/borrows">
          <el-icon><List /></el-icon><span>借阅记录</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <span class="title">图书管理系统 · 管理端</span>
        <div class="user">
          <span>管理员：{{ user?.realName || user?.username }}</span>
          <el-button link type="warning" @click="logout">退出登录</el-button>
        </div>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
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
  router.push('/admin/login')
}
</script>

<style scoped>
.layout { min-height: 100vh; }
.aside { background: #1f2d3d; }
.logo { color: #fff; font-size: 16px; font-weight: 600; height: 60px; display: flex; align-items: center; justify-content: center; gap: 8px; background: #18222e; }
.header { display: flex; align-items: center; justify-content: space-between; background: #fff; border-bottom: 1px solid #eee; }
.title { font-size: 16px; font-weight: 600; }
.user { display: flex; align-items: center; gap: 12px; }
</style>
