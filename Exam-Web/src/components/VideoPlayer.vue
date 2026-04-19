<template>
  <video v-if="src" :src="src" controls class="video" />
  <span v-else class="empty">暂无视频地址</span>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { resolveMediaUrl } from '@/utils/url'

const props = defineProps<{
  videoUrl: string
}>()

const src = computed(() => (props.videoUrl ? resolveMediaUrl(props.videoUrl) : ''))
</script>

<style scoped>
.video {
  width: 100%;
  max-height: 480px;
  background: #000;
  border-radius: 8px;
}
.empty {
  color: var(--el-text-color-secondary);
}
</style>
