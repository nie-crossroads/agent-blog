import { reactive } from 'vue'

export interface UploadTask {
  id: number
  name: string
  percent: number
}

export const uploadTasks = reactive<UploadTask[]>([])

let nextId = 0

export function beginUpload(name: string) {
  const task: UploadTask = { id: ++nextId, name, percent: 1 }
  uploadTasks.push(task)
  return task.id
}

export function setUploadPercent(id: number, percent: number) {
  const task = uploadTasks.find((item) => item.id === id)
  if (!task) return
  const next = Math.min(100, Math.max(1, Math.round(percent)))
  if (next > task.percent) task.percent = next
}

export function finishUpload(id: number) {
  const index = uploadTasks.findIndex((item) => item.id === id)
  if (index >= 0) uploadTasks.splice(index, 1)
}
