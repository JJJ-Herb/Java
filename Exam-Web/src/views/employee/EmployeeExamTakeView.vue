<template>
  <el-card v-loading="pageLoading" shadow="never">
    <el-button @click="$router.push({ name: 'employee-exams' })">返回考试列表</el-button>
    <template v-if="paper.length">
      <h2 class="title">{{ examTitle }}</h2>
      <p v-if="startTime" class="meta">开考时间：{{ startTime }}</p>

      <div v-for="(q, idx) in paper" :key="q.id" class="q-block">
        <div class="q-head">
          <span class="no">{{ idx + 1 }}.</span>
          <span class="type">[{{ typeLabel(q.type) }}]</span>
          <span class="score">{{ q.score }} 分</span>
        </div>
        <p class="content">{{ q.content }}</p>

        <el-radio-group
          v-if="q.type === 'SINGLE'"
          v-model="singleAnswers[q.id]"
          class="opts"
        >
          <el-radio v-for="o in q.options" :key="o.id" :value="o.id" class="opt-line">
            {{ o.optionLabel }}. {{ o.content }}
          </el-radio>
        </el-radio-group>

        <el-checkbox-group v-else-if="q.type === 'MULTIPLE'" v-model="multiAnswers[q.id]" class="opts">
          <el-checkbox v-for="o in q.options" :key="o.id" :value="o.id" class="opt-line">
            {{ o.optionLabel }}. {{ o.content }}
          </el-checkbox>
        </el-checkbox-group>

        <el-input
          v-else
          v-model="essayAnswers[q.id]"
          type="textarea"
          :rows="4"
          placeholder="请输入答案"
        />
      </div>

      <div class="actions">
        <el-button type="primary" size="large" :loading="submitting" @click="onSubmit">交卷</el-button>
      </div>
    </template>
  </el-card>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as api from '@/api/employee/exams'
import type { PaperQuestion, QuestionType } from '@/types/api'

const route = useRoute()
const router = useRouter()
const examId = Number(route.params.examId)

const pageLoading = ref(true)
const submitting = ref(false)
const examTitle = ref('')
const startTime = ref('')
const recordId = ref(0)
const paper = ref<PaperQuestion[]>([])

const singleAnswers = reactive<Record<number, number | undefined>>({})
const multiAnswers = reactive<Record<number, number[]>>({})
const essayAnswers = reactive<Record<number, string>>({})

function typeLabel(t: QuestionType) {
  if (t === 'SINGLE') return '单选'
  if (t === 'MULTIPLE') return '多选'
  return '简答'
}

function buildUserChoice(q: PaperQuestion): string {
  if (q.type === 'SINGLE') {
    const id = singleAnswers[q.id]
    if (id == null) return '[]'
    return `[${id}]`
  }
  if (q.type === 'MULTIPLE') {
    const ids = multiAnswers[q.id] || []
    return `[${ids.join(',')}]`
  }
  return essayAnswers[q.id] ?? ''
}

async function onSubmit() {
  await ElMessageBox.confirm('确定交卷？提交后不可修改。', '确认交卷', { type: 'warning' })
  submitting.value = true
  try {
    const answers = paper.value.map((q) => ({
      questionId: q.id,
      userChoice: buildUserChoice(q),
    }))
    const res = await api.submitExam({ recordId: recordId.value, answers })
    await ElMessageBox.alert(
      `得分：${res.score} / 及格分：${res.passScore}，${res.passed ? '已通过' : '未通过'}`,
      '交卷成功',
      { type: res.passed ? 'success' : 'info' }
    )
    router.push({ name: 'employee-exam-records' })
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  pageLoading.value = true
  try {
    const start = await api.startExam(examId)
    recordId.value = start.recordId
    startTime.value = start.startTime

    const paperData = await api.getPaper(examId)

    if (!paperData || !Array.isArray(paperData.questions)) {
      ElMessage.error('试卷数据格式异常：缺少题目列表')
      router.push({ name: 'employee-exams' })
      return
    }

    paper.value = paperData.questions
    paperData.questions.forEach((q) => {
      if (q.type === 'MULTIPLE') multiAnswers[q.id] = []
    })
    examTitle.value =
      paperData.title || (route.query.title as string) || `考试 #${examId}`
  } catch {
    // 业务/网络错误已由 request 拦截器提示 message，此处不再重复 Toast
    router.push({ name: 'employee-exams' })
  } finally {
    pageLoading.value = false
  }
})
</script>

<style scoped>
.title {
  margin-top: 16px;
}
.meta {
  color: var(--el-text-color-secondary);
  font-size: 14px;
}
.q-block {
  margin: 24px 0;
  padding: 16px;
  background: var(--el-bg-color);
  border-radius: 8px;
  border: 1px solid var(--el-border-color-lighter);
}
.q-head {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}
.no {
  font-weight: 600;
}
.type {
  color: var(--el-color-primary);
  font-size: 13px;
}
.score {
  color: var(--el-text-color-secondary);
  font-size: 13px;
}
.content {
  margin: 0 0 12px;
  white-space: pre-wrap;
}
.opts {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 8px;
}
.opt-line {
  margin-right: 0;
  height: auto;
  white-space: normal;
}
.actions {
  margin-top: 32px;
}
</style>
