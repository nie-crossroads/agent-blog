<script setup lang="ts">
import { uploadTasks } from '@/api/uploadProgress'
</script>

<template>
  <div v-if="uploadTasks.length" class="upload-progress" role="status" aria-live="polite">
    <p class="title">正在上传</p>
    <div v-for="task in uploadTasks" :key="task.id" class="row">
      <div class="meta">
        <span class="name" :title="task.name">{{ task.name }}</span>
        <span class="state">{{ task.percent }}%</span>
      </div>
      <el-progress :percentage="task.percent" :stroke-width="6" :show-text="false" />
    </div>
  </div>
</template>

<style scoped lang="scss">
.upload-progress {
  position: fixed;
  left: 50%;
  bottom: 24px;
  transform: translateX(-50%);
  z-index: 4000;
  width: 320px;
  max-height: 280px;
  overflow: auto;
  padding: 14px 16px 12px;
  border-radius: 10px;
  background: var(--el-bg-color);
  border: 1px solid var(--el-border-color-lighter);
  box-shadow: var(--el-box-shadow-light);
}

.title {
  margin: 0 0 10px;
  font-size: 13px;
  color: var(--el-text-color-secondary);
}

.row + .row {
  margin-top: 12px;
}

.meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 6px;
  font-size: 13px;
}

.name {
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  color: var(--el-text-color-primary);
}

.state {
  flex-shrink: 0;
  color: var(--el-text-color-secondary);
}
</style>
