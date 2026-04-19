<template>
  <el-card v-loading="loading" shadow="never">
    <el-button @click="$router.back()">返回</el-button>
    <template v-if="record">
      <h2>{{ examTitle }}</h2>
      <el-descriptions :column="2" border class="summary">
        <el-descriptions-item label="得分">{{ record.score ?? '—' }}</el-descriptions-item>
        <el-descriptions-item label="是否通过">
          <el-tag :type="record.passed ? 'success' : 'info'" size="small">
            {{ record.passed ? '通过' : '未通过' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">{{ record.status ?? '—' }}</el-descriptions-item>
        <el-descriptions-item label="开考时间">{{ record.startTime ?? '—' }}</el-descriptions-item>
        <el-descriptions-item label="交卷时间" :span="2">{{ record.submitTime ?? '—' }}</el-descriptions-item>
      </el-descriptions>

      <h3>作答明细</h3>
      <el-table :data="answers" border stripe>
        <el-table-column prop="content" label="题干" min-width="200" show-overflow-tooltip />
        <el-table-column prop="type" label="题型" width="88" />
        <el-table-column prop="userChoice" label="我的答案" min-width="160" show-overflow-tooltip />
        <el-table-column prop="gradedScore" label="得分" width="88">
          <template #default="{ row }">
            {{ row.gradedScore != null ? row.gradedScore : '—' }}
          </template>
        </el-table-column>
      </el-table>
    </template>
  </el-card>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import * as api from '@/api/employee/exams'
import type { ExamRecord } from '@/types/api'

const route = useRoute()
const recordId = Number(route.params.recordId)

const loading = ref(true)
const record = ref<ExamRecord | null>(null)
const examTitle = ref('')
const answers = ref<
  Array<{
    questionId?: number
    content?: string
    userChoice?: string
    gradedScore?: number | null
    type?: string
  }>
>([])

onMounted(async () => {
  loading.value = true
  try {
    const data = await api.getExamRecordDetail(recordId)
    record.value = data.record
    examTitle.value = data.examTitle
    answers.value = data.answers || []
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.summary {
  margin: 16px 0 24px;
}
h3 {
  margin-bottom: 12px;
}
</style>
