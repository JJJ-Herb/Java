<template>
  <el-card v-loading="loading" shadow="never">
    <el-button class="back" @click="$router.back()">返回</el-button>
    <template v-if="course">
      <h2>{{ course.title }}</h2>
      <p class="desc">{{ course.description || '暂无简介' }}</p>
      <el-divider />
      <h3>视频课时</h3>
      <el-empty v-if="!videos.length" description="暂无视频" />
      <div v-for="v in videos" :key="v.id" class="video-block">
        <h4>{{ v.title }}</h4>
        <VideoPlayer :video-url="v.videoUrl" />
      </div>
    </template>
  </el-card>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import * as api from '@/api/employee/courses'
import VideoPlayer from '@/components/VideoPlayer.vue'
import type { Course, CourseVideo } from '@/types/api'

const route = useRoute()
const id = Number(route.params.id)

const loading = ref(true)
const course = ref<Course | null>(null)
const videos = ref<CourseVideo[]>([])

onMounted(async () => {
  loading.value = true
  try {
    const data = await api.getCourseDetail(id)
    course.value = data.course
    videos.value = data.videos || []
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.back {
  margin-bottom: 12px;
}
.desc {
  color: var(--el-text-color-secondary);
  white-space: pre-wrap;
}
.video-block {
  margin-bottom: 24px;
}
.video-block h4 {
  margin-bottom: 8px;
}
</style>
