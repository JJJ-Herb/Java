<template>
  <div class="page">
    <el-card class="card" shadow="hover">
      <template #header>
        <span>员工考试系统 · 登录</span>
      </template>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px" @submit.prevent>
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" autocomplete="username" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            show-password
            autocomplete="current-password"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" native-type="submit" @click="onSubmit">
            登录
          </el-button>
        </el-form-item>
      </el-form>
      <p class="register-link">
        <router-link :to="{ name: 'register' }">员工注册</router-link>
      </p>
      <p class="hint">默认经理账号：admin / admin123</p>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import type { FormInstance, FormRules } from 'element-plus'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const route = useRoute()
const router = useRouter()
const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive({
  username: '',
  password: '',
})

const rules: FormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

async function onSubmit() {
  await formRef.value?.validate().catch(() => Promise.reject())
  loading.value = true
  try {
    await auth.login(form.username, form.password)
    const redirect = (route.query.redirect as string) || ''
    if (redirect && redirect.startsWith('/')) {
      router.replace(redirect)
    } else if (auth.role === 'MANAGER') {
      router.replace({ name: 'manager-users' })
    } else {
      router.replace({ name: 'employee-courses' })
    }
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f0f4ff 0%, #e8f4fc 100%);
}
.card {
  width: 400px;
  max-width: 90vw;
}
.register-link {
  margin: 0 0 8px;
  font-size: 14px;
}
.register-link a {
  color: var(--el-color-primary);
  text-decoration: none;
}
.register-link a:hover {
  text-decoration: underline;
}
.hint {
  margin: 0;
  font-size: 12px;
  color: var(--el-text-color-secondary);
}
</style>
