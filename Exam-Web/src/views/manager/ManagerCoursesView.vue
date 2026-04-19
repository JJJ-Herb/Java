<template>
  <el-card shadow="never">
    <div class="toolbar">
      <el-button type="primary" @click="openEdit()">新建课程</el-button>
    </div>
    <el-table :data="table.records" v-loading="loading" border stripe>
      <el-table-column prop="id" label="ID" width="72" />
      <el-table-column prop="title" label="标题" min-width="160" />
      <el-table-column prop="published" label="发布" width="100">
        <template #default="{ row }">
          <el-switch
            :model-value="row.published === true"
            @change="(v: string | number | boolean) => onPublish(row, !!v)"
          />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="$router.push({ name: 'manager-course-videos', params: { courseId: row.id } })">
            视频
          </el-button>
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="onDelete(row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑课程' : '新建课程'" width="520px" @closed="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="88px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="说明" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="封面URL" prop="coverUrl">
          <el-input v-model="form.coverUrl" placeholder="可选" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitForm">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import * as api from '@/api/manager/courses'
import type { Course, PageResult } from '@/types/api'

const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInstance>()

const query = reactive({ current: 1, size: 10 })
const table = reactive<PageResult<Course>>({
  current: 1,
  size: 10,
  total: 0,
  records: [],
})

const form = reactive({
  title: '',
  description: '',
  coverUrl: '',
})

const rules: FormRules = {
  title: [{ required: true, message: '必填', trigger: 'blur' }],
}

/** 与 el-switch 一致，避免 undefined/0/1 与布尔混用导致误触 change */
function toPublishedFlag(v: unknown): boolean {
  return v === true || v === 1
}

async function load() {
  loading.value = true
  try {
    const data = await api.fetchCourses({ ...query })
    table.current = data.current
    table.size = data.size
    table.total = data.total
    table.records = data.records.map((r) => ({
      ...r,
      published: toPublishedFlag(r.published),
    }))
  } finally {
    loading.value = false
  }
}

function openEdit(row?: Course) {
  editingId.value = row?.id ?? null
  form.title = row?.title ?? ''
  form.description = row?.description ?? ''
  form.coverUrl = row?.coverUrl ?? ''
  dialogVisible.value = true
}

function resetForm() {
  editingId.value = null
  form.title = ''
  form.description = ''
  form.coverUrl = ''
  formRef.value?.resetFields()
}

async function submitForm() {
  await formRef.value?.validate().catch(() => Promise.reject())
  saving.value = true
  try {
    const body = {
      title: form.title,
      description: form.description || undefined,
      coverUrl: form.coverUrl || undefined,
    }
    if (editingId.value) {
      await api.updateCourse(editingId.value, body)
      ElMessage.success('已更新')
    } else {
      await api.createCourse(body)
      ElMessage.success('已创建')
    }
    dialogVisible.value = false
    await load()
  } finally {
    saving.value = false
  }
}

async function onPublish(row: Course, published: boolean) {
  const current = row.published === true
  if (published === current) return
  try {
    await api.publishCourse(row.id, published)
    ElMessage.success(published ? '已发布' : '已下架')
    await load()
  } catch {
    await load()
  }
}

async function onDelete(row: Course) {
  await ElMessageBox.confirm(`确定删除课程「${row.title}」？`, '确认', { type: 'warning' })
  await api.deleteCourse(row.id)
  ElMessage.success('已删除')
  await load()
}

onMounted(load)
</script>

<style scoped>
.toolbar {
  margin-bottom: 16px;
}
.pager {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
