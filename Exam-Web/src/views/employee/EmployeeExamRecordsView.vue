<template>
  <el-card shadow="never">
    <el-table :data="table.records" v-loading="loading" border stripe>
      <el-table-column prop="id" label="记录ID" width="88" />
      <el-table-column prop="examId" label="考试ID" width="88" />
      <el-table-column prop="score" label="得分" width="88" />
      <el-table-column prop="passed" label="通过" width="80">
        <template #default="{ row }">
          <el-tag :type="row.passed ? 'success' : 'info'" size="small">
            {{ row.passed ? '是' : '否' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100" />
      <el-table-column prop="startTime" label="开考" min-width="160" />
      <el-table-column prop="submitTime" label="交卷" min-width="160" />
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button
            type="primary"
            link
            @click="$router.push({ name: 'employee-exam-record-detail', params: { recordId: row.id } })"
          >
            详情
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
import type { ExamRecord, PageResult } from '@/types/api'

const loading = ref(false)
const query = reactive({ current: 1, size: 10 })
const table = reactive<PageResult<ExamRecord>>({
  current: 1,
  size: 10,
  total: 0,
  records: [],
})

async function load() {
  loading.value = true
  try {
    const data = await api.fetchExamRecords({ ...query })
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
