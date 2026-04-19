<template>
  <el-card shadow="never">
    <div class="toolbar">
      <el-radio-group v-model="roleFilter" @change="onRoleFilterChange">
        <el-radio-button label="all">全部</el-radio-button>
        <el-radio-button label="MANAGER">经理</el-radio-button>
        <el-radio-button label="EMPLOYEE">员工</el-radio-button>
      </el-radio-group>
      <el-button type="primary" @click="openCreate">新建用户</el-button>
    </div>
    <el-table :data="table.records" v-loading="loading" border stripe>
      <el-table-column label="用户ID" width="96">
        <template #default="{ row }">
          {{ row.userId ?? row.id ?? '—' }}
        </template>
      </el-table-column>
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="realName" label="姓名" />
      <el-table-column prop="role" label="角色" width="100" />
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="{ row }">
          <el-button
            link
            type="danger"
            :disabled="isCurrentUser(row) || disableId === (row.userId ?? row.id)"
            @click="onDisable(row)"
          >
            禁用
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pager">
      <el-pagination
        v-model:current-page="query.current"
        v-model:page-size="query.size"
        :total="table.total"
        layout="total, prev, pager, next, sizes"
        :page-sizes="[10, 20, 50]"
        @current-change="load"
        @size-change="load"
      />
    </div>

    <el-dialog v-model="dialogVisible" title="新建用户" width="480px" @closed="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="88px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" autocomplete="off" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password autocomplete="new-password" />
        </el-form-item>
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="form.realName" placeholder="可选" />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="form.role" placeholder="默认员工（可不选）" clearable style="width: 100%">
            <el-option label="员工" value="EMPLOYEE" />
            <el-option label="经理" value="MANAGER" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitCreate">确定</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import * as api from '@/api/manager/users'
import type { ManagedUser, PageResult, Role } from '@/types/api'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const formRef = ref<FormInstance>()
const disableId = ref<number | null>(null)

const roleFilter = ref<'all' | 'MANAGER' | 'EMPLOYEE'>('all')

const query = reactive({ current: 1, size: 10 })
const table = reactive<PageResult<ManagedUser>>({
  current: 1,
  size: 10,
  total: 0,
  records: [],
})

const form = reactive<{
  username: string
  password: string
  realName: string
  role: Role | undefined
}>({
  username: '',
  password: '',
  realName: '',
  role: undefined,
})

const rules: FormRules = {
  username: [{ required: true, message: '必填', trigger: 'blur' }],
  password: [{ required: true, message: '必填', trigger: 'blur' }],
}

function rowUserId(row: ManagedUser): number | undefined {
  const v = row.userId ?? row.id
  return typeof v === 'number' ? v : undefined
}

function isCurrentUser(row: ManagedUser) {
  const id = rowUserId(row)
  return id != null && id === auth.user?.userId
}

function onRoleFilterChange() {
  query.current = 1
  load()
}

async function load() {
  loading.value = true
  try {
    const params: Parameters<typeof api.fetchUsers>[0] = { ...query }
    if (roleFilter.value !== 'all') {
      params.role = roleFilter.value
    }
    const data = await api.fetchUsers(params)
    table.current = data.current
    table.size = data.size
    table.total = data.total
    table.records = data.records
  } finally {
    loading.value = false
  }
}

function openCreate() {
  dialogVisible.value = true
}

function resetForm() {
  form.username = ''
  form.password = ''
  form.realName = ''
  form.role = undefined
  formRef.value?.resetFields()
}

async function submitCreate() {
  await formRef.value?.validate().catch(() => Promise.reject())
  saving.value = true
  try {
    const body: api.CreateUserRequest = {
      username: form.username,
      password: form.password,
    }
    if (form.realName.trim()) body.realName = form.realName.trim()
    if (form.role === 'MANAGER') body.role = 'MANAGER'
    else if (form.role === 'EMPLOYEE') body.role = 'EMPLOYEE'
    await api.createUser(body)
    ElMessage.success('创建成功')
    dialogVisible.value = false
    await load()
  } finally {
    saving.value = false
  }
}

async function onDisable(row: ManagedUser) {
  const id = rowUserId(row)
  if (id == null) {
    ElMessage.warning('无法识别用户 ID')
    return
  }
  await ElMessageBox.confirm(
    '将禁用该账号，禁用后无法登录。确定继续？',
    '禁用账号',
    { type: 'warning' }
  )
  disableId.value = id
  try {
    await api.disableUser(id)
    ElMessage.success('已禁用')
    await load()
  } finally {
    disableId.value = null
  }
}

onMounted(load)
</script>

<style scoped>
.toolbar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;
}
.pager {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
