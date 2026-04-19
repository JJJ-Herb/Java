<template>
  <el-container class="layout">
    <el-aside width="220px" class="aside">
      <div class="brand">学习考试</div>
      <el-menu :default-active="active" router>
        <el-menu-item index="/employee/courses">课程学习</el-menu-item>
        <el-menu-item index="/employee/exams">考试</el-menu-item>
        <el-menu-item index="/employee/exam-records">答卷记录</el-menu-item>
        <template v-if="auth.isManager">
          <el-divider />
          <el-menu-item index="/manager/users">返回管理后台</el-menu-item>
        </template>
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
