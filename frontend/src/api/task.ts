import request from '@/utils/request'
import type { PageResult, TaskForm, TaskQuery, TaskVO } from '@/types'

export function listMyTasks(params: TaskQuery): Promise<PageResult<TaskVO>> {
  return request.get('/tasks', { params })
}

export function getTask(id: number): Promise<TaskVO> {
  return request.get(`/tasks/${id}`)
}

export function createTask(data: TaskForm): Promise<number> {
  return request.post('/tasks', data)
}

export function updateTask(id: number, data: TaskForm): Promise<void> {
  return request.put(`/tasks/${id}`, data)
}

export function deleteTask(id: number): Promise<void> {
  return request.delete(`/tasks/${id}`)
}
