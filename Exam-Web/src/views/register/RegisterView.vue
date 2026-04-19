<template>
  <div class="page">
    <el-card class="card" shadow="hover">
      <template #header>
        <span>员工注册</span>
      </template>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="88px" @submit.prevent>
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" autocomplete="username" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            show-password
            autocomplete="new-password"
          />
        </el-form-item>
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="form.realName" placeholder="可选" autocomplete="name" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" native-type="submit" @click="onSubmit">
            注册并进入
          </el-button>
        </el-form-item>
      </el-form>
      <p class="footer-link">
        <router-link :to="{ name: 'login' }">已有账号？去登录</router-link>
      </p>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import type { FormInstance, FormRules } from 'element-plus'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const router = useRouter()
const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive({
  username: '',
  password: '',
  realName: '',
})

const rules: FormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少 6 位', trigger: 'blur' },
  ],
}

async function onSubmit() {
  await formRef.value?.validate().catch(() => Promise.reject())
  loading.value = true
  try {
    await auth.register(form.username, form.password, form.realName)
    router.replace({ name: 'employee-courses' })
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
  width: 420px;
  max-width: 90vw;
}
.footer-link {
  margin: 0;
  font-size: 14px;
}
.footer-link a {
  color: var(--el-color-primary);
  text-decoration: none;
}
.footer-link a:hover {
  text-decoration: underline;
}
</style>
