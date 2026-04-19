<template>
  <el-card shadow="never">
    <div class="toolbar">
      <el-button type="primary" @click="openEdit()">新建考试</el-button>
    </div>
    <el-table :data="table.records" v-loading="loading" border stripe>
      <el-table-column prop="id" label="ID" width="72" />
      <el-table-column prop="title" label="标题" min-width="140" />
      <el-table-column prop="durationMinutes" label="时长(分)" width="100" />
      <el-table-column prop="passScore" label="及格分" width="88" />
      <el-table-column prop="totalScore" label="总分" width="72" />
      <el-table-column prop="published" label="发布" width="100">
        <template #default="{ row }">
          <el-switch
            :model-value="row.published === true"
            @change="(v: string | number | boolean) => onPublish(row, !!v)"
          />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="$router.push({ name: 'manager-exam-edit', params: { examId: row.id } })">
            题目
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

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑考试' : '新建考试'" width="560px" @closed="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
        <el-form-item label="关联课程" prop="courseId">
          <el-select v-model="form.courseId" clearable placeholder="可选" style="width: 100%">
            <el-option
              v-for="c in courseOptions"
              :key="c.id"
              :label="c.title"
              :value="c.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="说明" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="考试时长(分)" prop="durationMinutes">
          <el-input-number v-model="form.durationMinutes" :min="1" />
        </el-form-item>
        <el-form-item label="及格分" prop="passScore">
          <el-input-number v-model="form.passScore" :min="0" />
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
import * as examApi from '@/api/manager/exams'
import * as courseApi from '@/api/manager/courses'
import type { Course, Exam, PageResult } from '@/types/api'

const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInstance>()
const courseOptions = ref<Course[]>([])

const query = reactive({ current: 1, size: 10 })
const table = reactive<PageResult<Exam>>({
  current: 1,
  size: 10,
  total: 0,
  records: [],
})

const form = reactive<{
  courseId: number | null
  title: string
  description: string
  durationMinutes: number
  passScore: number
}>({
  courseId: null,
  title: '',
  description: '',
  durationMinutes: 60,
  passScore: 60,
})

const rules: FormRules = {
  title: [{ required: true, message: '必填', trigger: 'blur' }],
  durationMinutes: [{ required: true, message: '必填', trigger: 'change' }],
  passScore: [{ required: true, message: '必填', trigger: 'change' }],
}

function toPublishedFlag(v: unknown): boolean {
  return v === true || v === 1
}

async function loadCourses() {
  const data = await courseApi.fetchCourses({ current: 1, size: 500 })
  courseOptions.value = data.records
}

async function load() {
  loading.value = true
  try {
    const data = await examApi.fetchExams({ ...query })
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

function openEdit(row?: Exam) {
  editingId.value = row?.id ?? null
  form.courseId = row?.courseId ?? null
  form.title = row?.title ?? ''
  form.description = row?.description ?? ''
  form.durationMinutes = row?.durationMinutes ?? 60
  form.passScore = row?.passScore ?? 60
  dialogVisible.value = true
}

function resetForm() {
  editingId.value = null
  form.courseId = null
  form.title = ''
  form.description = ''
  form.durationMinutes = 60
  form.passScore = 60
  formRef.value?.resetFields()
}

async function submitForm() {
  await formRef.value?.validate().catch(() => Promise.reject())
  saving.value = true
  try {
    const body = {
      courseId: form.courseId,
      title: form.title,
      description: form.description || undefined,
      durationMinutes: form.durationMinutes,
      passScore: form.passScore,
    }
    if (editingId.value) {
      await examApi.updateExam(editingId.value, body)
      ElMessage.success('已更新')
    } else {
      await examApi.createExam(body)
      ElMessage.success('已创建')
    }
    dialogVisible.value = false
    await load()
  } finally {
    saving.value = false
  }
}

async function onPublish(row: Exam, published: boolean) {
  const current = row.published === true
  if (published === current) return
  try {
    await examApi.publishExam(row.id, published)
    ElMessage.success(published ? '已发布' : '已下架')
    await load()
  } catch {
    await load()
  }
}

async function onDelete(row: Exam) {
  await ElMessageBox.confirm(`确定删除考试「${row.title}」？`, '确认', { type: 'warning' })
  await examApi.deleteExam(row.id)
  ElMessage.success('已删除')
  await load()
}

onMounted(async () => {
  await loadCourses()
  await load()
})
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
