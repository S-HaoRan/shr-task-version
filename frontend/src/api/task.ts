import request from '@/utils/request'
import type { PageResult, TaskForm, TaskQuery, TaskVO } from '@/types'

/** 分页查询"我的任务"，支持状态/优先级筛选与标题关键词搜索 */
export function listMyTasks(params: TaskQuery): Promise<PageResult<TaskVO>> {
  return request.get('/tasks', { params })
}

/** 查询任务详情（后端会校验归属，越权时返回业务错误） */
export function getTask(id: number): Promise<TaskVO> {
  return request.get(`/tasks/${id}`)
}

/** 新建任务，返回新任务 ID */
export function createTask(data: TaskForm): Promise<number> {
  return request.post('/tasks', data)
}

/** 更新指定 ID 的任务 */
export function updateTask(id: number, data: TaskForm): Promise<void> {
  return request.put(`/tasks/${id}`, data)
}

/** 删除指定 ID 的任务（后端逻辑删除） */
export function deleteTask(id: number): Promise<void> {
  return request.delete(`/tasks/${id}`)
}
