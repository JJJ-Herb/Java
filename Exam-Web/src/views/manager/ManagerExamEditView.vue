<template>
  <el-card v-loading="pageLoading" shadow="never">
    <div class="toolbar">
      <el-button @click="$router.push({ name: 'manager-exams' })">返回列表</el-button>
    </div>

    <template v-if="exam">
      <h3 class="section-title">考试信息</h3>
      <el-form ref="metaFormRef" :model="meta" :rules="metaRules" label-width="120px" class="meta-form">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="标题" prop="title">
              <el-input v-model="meta.title" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="关联课程" prop="courseId">
              <el-select v-model="meta.courseId" clearable placeholder="可选" style="width: 100%">
                <el-option v-for="c in courseOptions" :key="c.id" :label="c.title" :value="c.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="说明" prop="description">
              <el-input v-model="meta.description" type="textarea" :rows="2" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="时长(分钟)" prop="durationMinutes">
              <el-input-number v-model="meta.durationMinutes" :min="1" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="及格分" prop="passScore">
              <el-input-number v-model="meta.passScore" :min="0" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label=" ">
              <el-button type="primary" :loading="metaSaving" @click="saveMeta">保存信息</el-button>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <el-divider />

      <div class="questions-head">
        <h3 class="section-title">题目（全量替换）</h3>
        <el-button type="primary" @click="addQuestion">添加题目</el-button>
      </div>

      <el-empty v-if="!questions.length" description="暂无题目，请添加" />

      <el-card v-for="(q, qi) in questions" :key="qi" class="q-card" shadow="hover">
        <template #header>
          <div class="q-card-head">
            <span>第 {{ qi + 1 }} 题</span>
            <el-button type="danger" link @click="removeQuestion(qi)">删除本题</el-button>
          </div>
        </template>
        <el-form label-width="100px">
          <el-form-item label="题型">
            <el-select v-model="q.type" style="width: 200px" @change="onTypeChange(q)">
              <el-option label="单选" value="SINGLE" />
              <el-option label="多选" value="MULTIPLE" />
              <el-option label="简答" value="ESSAY" />
            </el-select>
          </el-form-item>
          <el-form-item label="题干">
            <el-input v-model="q.content" type="textarea" :rows="2" />
          </el-form-item>
          <el-form-item label="分值">
            <el-input-number v-model="q.score" :min="0" />
          </el-form-item>
        </el-form>

        <template v-if="q.type !== 'ESSAY'">
          <div class="opts-toolbar">
            <span>选项</span>
            <el-button size="small" @click="addOption(q)">添加选项</el-button>
          </div>
          <el-table :data="q.options" border size="small">
            <el-table-column label="标签" width="100">
              <template #default="{ row }">
                <el-input v-model="row.optionLabel" placeholder="A" />
              </template>
            </el-table-column>
            <el-table-column label="内容">
              <template #default="{ row }">
                <el-input v-model="row.content" />
              </template>
            </el-table-column>
            <el-table-column label="正确答案" width="120">
              <template #default="{ row }">
                <el-switch
                  :model-value="row.correct === 1"
                  @update:model-value="(v: string | number | boolean) => setCorrect(q, row, !!v)"
                />
              </template>
            </el-table-column>
            <el-table-column label="" width="80">
              <template #default="{ $index }">
                <el-button type="danger" link @click="q.options.splice($index, 1)">删</el-button>
              </template>
            </el-table-column>
          </el-table>
        </template>
      </el-card>

      <div class="footer-actions">
        <el-button type="primary" size="large" :loading="qSaving" @click="saveQuestions">保存全部题目</el-button>
      </div>
    </template>
  </el-card>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import * as examApi from '@/api/manager/exams'
import * as courseApi from '@/api/manager/courses'
import type { Course, Exam, ExamOption, ExamQuestion, QuestionType } from '@/types/api'

const route = useRoute()
const examId = Number(route.params.examId)

const pageLoading = ref(true)
const metaSaving = ref(false)
const qSaving = ref(false)
const exam = ref<Exam | null>(null)
const courseOptions = ref<Course[]>([])

const metaFormRef = ref<FormInstance>()
const meta = reactive({
  title: '',
  description: '',
  courseId: null as number | null,
  durationMinutes: 60,
  passScore: 60,
})
const metaRules: FormRules = {
  title: [{ required: true, message: '必填', trigger: 'blur' }],
}

interface EditableOption extends ExamOption {}
interface EditableQuestion extends Omit<ExamQuestion, 'id'> {
  id?: number
  options: EditableOption[]
}

const questions = ref<EditableQuestion[]>([])

function emptyOption(label: string): EditableOption {
  return { optionLabel: label, content: '', correct: 0, sortOrder: 0 }
}

function onTypeChange(q: EditableQuestion) {
  if (q.type === 'ESSAY') {
    q.options = []
  } else if (!q.options.length) {
    q.options = [emptyOption('A'), emptyOption('B')]
  }
}

function addQuestion() {
  questions.value.push({
    type: 'SINGLE',
    content: '',
    score: 10,
    sortOrder: questions.value.length,
    options: [emptyOption('A'), emptyOption('B')],
  })
}

function removeQuestion(index: number) {
  questions.value.splice(index, 1)
}

function addOption(q: EditableQuestion) {
  const n = q.options.length
  const label = String.fromCharCode(65 + n) || String(n + 1)
  q.options.push(emptyOption(label))
}

function setCorrect(q: EditableQuestion, row: EditableOption, v: boolean) {
  if (q.type === 'SINGLE') {
    q.options.forEach((o) => {
      o.correct = o === row ? (v ? 1 : 0) : 0
    })
    if (v) row.correct = 1
  } else {
    row.correct = v ? 1 : 0
  }
}

function validateQuestions(): string | null {
  for (let i = 0; i < questions.value.length; i++) {
    const q = questions.value[i]
    if (!q.content?.trim()) return `第 ${i + 1} 题题干不能为空`
    if (q.score < 0) return `第 ${i + 1} 题分值无效`
    if (q.type === 'SINGLE' || q.type === 'MULTIPLE') {
      if (!q.options.length) return `第 ${i + 1} 题请至少添加一个选项`
      const correctCount = q.options.filter((o) => o.correct === 1).length
      if (q.type === 'SINGLE' && correctCount !== 1) {
        return `第 ${i + 1} 题（单选）需恰好一个正确答案`
      }
      if (q.type === 'MULTIPLE' && correctCount < 1) {
        return `第 ${i + 1} 题（多选）至少一个正确答案`
      }
    }
  }
  return null
}

function buildPayload(): { questions: ExamQuestion[] } {
  return {
    questions: questions.value.map((q, qi) => ({
      type: q.type as QuestionType,
      content: q.content,
      score: q.score,
      sortOrder: qi,
      options:
        q.type === 'ESSAY'
          ? []
          : q.options.map((o, oi) => ({
              optionLabel: o.optionLabel,
              content: o.content,
              correct: o.correct,
              sortOrder: oi,
            })),
    })),
  }
}

async function load() {
  pageLoading.value = true
  try {
    const [courses, detail] = await Promise.all([
      courseApi.fetchCourses({ current: 1, size: 500 }),
      examApi.getExamDetail(examId),
    ])
    courseOptions.value = courses.records
    exam.value = detail.exam
    meta.title = detail.exam.title
    meta.description = detail.exam.description ?? ''
    meta.courseId = detail.exam.courseId ?? null
    meta.durationMinutes = detail.exam.durationMinutes
    meta.passScore = detail.exam.passScore
    questions.value = (detail.questions || []).map((q) => ({
      id: q.id,
      type: q.type,
      content: q.content,
      score: q.score,
      sortOrder: q.sortOrder,
      options: (q.options || []).map((o) => ({
        optionLabel: o.optionLabel,
        content: o.content,
        correct: o.correct,
        sortOrder: o.sortOrder,
      })),
    }))
  } finally {
    pageLoading.value = false
  }
}

async function saveMeta() {
  await metaFormRef.value?.validate().catch(() => Promise.reject())
  metaSaving.value = true
  try {
    await examApi.updateExam(examId, {
      courseId: meta.courseId,
      title: meta.title,
      description: meta.description || undefined,
      durationMinutes: meta.durationMinutes,
      passScore: meta.passScore,
    })
    ElMessage.success('考试信息已保存')
    await load()
  } finally {
    metaSaving.value = false
  }
}

async function saveQuestions() {
  const err = validateQuestions()
  if (err) {
    ElMessage.warning(err)
    return
  }
  qSaving.value = true
  try {
    await examApi.replaceQuestions(examId, buildPayload())
    ElMessage.success('题目已保存（全量替换）')
    await load()
  } finally {
    qSaving.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.toolbar {
  margin-bottom: 16px;
}
.section-title {
  margin: 0 0 12px;
  font-size: 16px;
}
.meta-form {
  max-width: 960px;
}
.questions-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}
.q-card {
  margin-bottom: 16px;
}
.q-card-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.opts-toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 8px 0;
}
.footer-actions {
  margin-top: 24px;
}
</style>
