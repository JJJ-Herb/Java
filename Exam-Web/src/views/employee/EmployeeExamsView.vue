<template>
  <el-card shadow="never">
    <el-table :data="table.records" v-loading="loading" border stripe>
      <el-table-column prop="id" label="ID" width="72" />
      <el-table-column prop="title" label="考试" min-width="160" />
      <el-table-column prop="durationMinutes" label="时长(分)" width="100" />
      <el-table-column prop="passScore" label="及格分" width="88" />
      <el-table-column prop="totalScore" label="总分" width="72" />
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="{ row }">
          <el-button
            type="primary"
            link
            @click="
              $router.push({
                name: 'employee-exam-take',
                params: { examId: row.id },
                query: { title: row.title },
              })
            "
          >
            进入考试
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
  </el-card>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import * as api from '@/api/employee/exams'
import type { Exam, PageResult } from '@/types/api'

const loading = ref(false)
const query = reactive({ current: 1, size: 10 })
const table = reactive<PageResult<Exam>>({
  current: 1,
  size: 10,
  total: 0,
  records: [],
})

async function load() {
  loading.value = true
  try {
    const data = await api.fetchPublishedExams({ ...query })
    table.current = data.current
    table.size = data.size
    table.total = data.total
    table.records = data.records
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.pager {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
