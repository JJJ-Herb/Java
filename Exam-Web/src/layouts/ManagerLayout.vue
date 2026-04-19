<template>
  <el-container class="layout">
    <el-aside width="220px" class="aside">
      <div class="brand">经理端</div>
      <el-menu :default-active="active" router>
        <el-menu-item index="/manager/users">用户管理</el-menu-item>
        <el-menu-item index="/manager/courses">课程管理</el-menu-item>
        <el-menu-item index="/manager/exams">考试管理</el-menu-item>
        <el-divider />
        <el-menu-item index="/employee/courses" title="同一账号联调员工端接口，非切换身份">
          学习端预览
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <span class="user">{{ auth.user?.realName || auth.user?.username }}</span>
        <el-button type="primary" link @click="onLogout">退出</el-button>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const active = computed(() => route.path)

function onLogout() {
  auth.logout()
  router.push({ name: 'login' })
}
</script>

<style scoped>
.layout {
  min-height: 100vh;
}
.aside {
  border-right: 1px solid var(--el-border-color);
}
.brand {
  padding: 20px 16px;
  font-weight: 600;
  font-size: 16px;
}
.header {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 12px;
  border-bottom: 1px solid var(--el-border-color);
}
.main {
  background: var(--el-fill-color-lighter);
}
</style>
