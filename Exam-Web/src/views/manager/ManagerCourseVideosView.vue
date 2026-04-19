<template>
  <el-card shadow="never">
    <div class="toolbar">
      <el-button @click="$router.back()">返回课程</el-button>
      <el-button type="primary" @click="openLinkDialog">添加外链视频</el-button>
      <el-button type="success" @click="openUploadDialog">上传视频</el-button>
    </div>
    <el-table :data="videos" v-loading="loading" border stripe>
      <el-table-column prop="sortOrder" label="排序" width="72" />
      <el-table-column prop="title" label="标题" />
      <el-table-column prop="videoUrl" label="地址" min-width="200" show-overflow-tooltip />
      <el-table-column prop="durationSec" label="时长(秒)" width="100" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="onDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="linkVisible" :title="editingVideo ? '编辑课时' : '外链课时'" width="520px" @closed="resetLink">
      <el-form ref="linkFormRef" :model="linkForm" :rules="linkRules" label-width="100px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="linkForm.title" />
        </el-form-item>
        <el-form-item label="视频URL" prop="videoUrl">
          <el-input v-model="linkForm.videoUrl" placeholder="https:// 或已有路径" />
        </el-form-item>
        <el-form-item label="时长(秒)" prop="durationSec">
          <el-input-number v-model="linkForm.durationSec" :min="0" />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="linkForm.sortOrder" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="linkVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitLink">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="uploadVisible" title="上传视频" width="520px" @closed="resetUpload">
      <el-form ref="uploadFormRef" :model="uploadForm" :rules="uploadRules" label-width="100px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="uploadForm.title" />
        </el-form-item>
        <el-form-item label="时长(秒)" prop="durationSec">
          <el-input-number v-model="uploadForm.durationSec" :min="0" />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="uploadForm.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="文件" prop="file">
          <el-upload
            :auto-upload="false"
            :limit="1"
            :on-change="onFileChange"
            :on-remove="() => (uploadFile = null)"
          >
            <el-button type="primary">选择文件</el-button>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="uploadVisible = false">取消</el-button>
        <el-button type="primary" :loading="uploading" @click="submitUpload">上传</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules, UploadFile } from 'element-plus'
import * as api from '@/api/manager/courses'
import { uploadCourseVideo } from '@/api/manager/upload'
import type { CourseVideo } from '@/types/api'

const route = useRoute()
const courseId = computed(() => Number(route.params.courseId))

const loading = ref(false)
const saving = ref(false)
const uploading = ref(false)
const videos = ref<CourseVideo[]>([])

const linkVisible = ref(false)
const editingVideo = ref<CourseVideo | null>(null)
const linkFormRef = ref<FormInstance>()
const linkForm = reactive({
  title: '',
  videoUrl: '',
  durationSec: 0,
  sortOrder: 0,
})
const linkRules: FormRules = {
  title: [{ required: true, message: '必填', trigger: 'blur' }],
  videoUrl: [{ required: true, message: '必填', trigger: 'blur' }],
}

const uploadVisible = ref(false)
const uploadFormRef = ref<FormInstance>()
const uploadFile = ref<File | null>(null)
const uploadForm = reactive({
  title: '',
  durationSec: 0,
  sortOrder: 0,
})
const uploadRules: FormRules = {
  title: [{ required: true, message: '必填', trigger: 'blur' }],
}

async function load() {
  loading.value = true
  try {
    videos.value = await api.fetchVideos(courseId.value)
  } finally {
    loading.value = false
  }
}

function openLinkDialog() {
  editingVideo.value = null
  linkForm.title = ''
  linkForm.videoUrl = ''
  linkForm.durationSec = 0
  linkForm.sortOrder = videos.value.length
  linkVisible.value = true
}

function openEdit(row: CourseVideo) {
  editingVideo.value = row
  linkForm.title = row.title
  linkForm.videoUrl = row.videoUrl
  linkForm.durationSec = row.durationSec ?? 0
  linkForm.sortOrder = row.sortOrder ?? 0
  linkVisible.value = true
}

function resetLink() {
  editingVideo.value = null
  linkFormRef.value?.resetFields()
}

async function submitLink() {
  await linkFormRef.value?.validate().catch(() => Promise.reject())
  saving.value = true
  try {
    const body = {
      title: linkForm.title,
      videoUrl: linkForm.videoUrl,
      durationSec: linkForm.durationSec,
      sortOrder: linkForm.sortOrder,
    }
    if (editingVideo.value) {
      await api.updateVideo(courseId.value, editingVideo.value.id, body)
      ElMessage.success('已更新')
    } else {
      await api.createVideo(courseId.value, body)
      ElMessage.success('已添加')
    }
    linkVisible.value = false
    await load()
  } finally {
    saving.value = false
  }
}

function openUploadDialog() {
  uploadForm.title = ''
  uploadForm.durationSec = 0
  uploadForm.sortOrder = videos.value.length
  uploadFile.value = null
  uploadVisible.value = true
}

function resetUpload() {
  uploadFile.value = null
  uploadFormRef.value?.resetFields()
}

function onFileChange(file: UploadFile) {
  uploadFile.value = file.raw ?? null
}

async function submitUpload() {
  await uploadFormRef.value?.validate().catch(() => Promise.reject())
  if (!uploadFile.value) {
    ElMessage.warning('请选择文件')
    return
  }
  uploading.value = true
  try {
    const fd = new FormData()
    fd.append('file', uploadFile.value)
    fd.append('title', uploadForm.title)
    fd.append('durationSec', String(uploadForm.durationSec ?? 0))
    fd.append('sortOrder', String(uploadForm.sortOrder ?? 0))
    await uploadCourseVideo(courseId.value, fd)
    ElMessage.success('上传成功')
    uploadVisible.value = false
    await load()
  } finally {
    uploading.value = false
  }
}

async function onDelete(row: CourseVideo) {
  await ElMessageBox.confirm(`确定删除「${row.title}」？`, '确认', { type: 'warning' })
  await api.deleteVideo(courseId.value, row.id)
  ElMessage.success('已删除')
  await load()
}

onMounted(load)
</script>

<style scoped>
.toolbar {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}
</style>
