import request from '@/utils/request'

/**
 * 获取任务列表
 * @param {Object} params - 查询参数
 * @param {string} [params.status] - 任务状态 (PENDING, COMPLETED, FAILED)
 * @param {number} [params.page] - 页码
 * @param {number} [params.size] - 每页大小
 * @returns {Promise} - 返回任务列表及分页信息
 */
export function getTasks(params) {
  return request({
    url: '/voice/tasks',
    method: 'get',
    params
  })
}

/**
 * 根据任务ID获取任务详情
 * @param {string} taskId - 任务ID
 * @returns {Promise} - 返回任务详情
 */
export function getTaskById(taskId) {
  return request({
    url: `/voice/task/${taskId}`,
    method: 'get'
  })
}

/**
 * 取消任务
 * @param {string} taskId - 任务ID
 * @returns {Promise}
 */
export function cancelTask(taskId) {
  return request({
    url: `/voice/task/${taskId}/cancel`,
    method: 'post'
  })
}

/**
 * 删除任务
 * @param {string} taskId - 任务ID
 * @returns {Promise}
 */
export function deleteTask(taskId) {
  return request({
    url: `/voice/task/${taskId}`,
    method: 'delete'
  })
}
