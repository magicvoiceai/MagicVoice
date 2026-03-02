import { ref } from 'vue'
import { getVoiceTaskStatus } from '@/api/voice'

/**
 * 任务轮询 Hook
 * @param {Object} options - 配置项
 * @param {number} options.interval - 轮询间隔(ms)，默认2000
 * @param {number} options.timeout - 超时时间(ms)，默认120000 (2分钟)
 */
export function useTaskPolling(options = {}) {
  const interval = options.interval || 6000
  const timeout = options.timeout || 600000  
  
  const isPolling = ref(false)
  const status = ref('IDLE') // IDLE, PENDING, PROCESSING, COMPLETED, FAILED, TIMEOUT
  const result = ref(null)
  const error = ref(null)
  
  let timer = null
  let startTime = 0

  const stopPolling = () => {
    if (timer) {
      clearInterval(timer)
      timer = null
    }
    isPolling.value = false
  }

  const checkStatus = async (taskId) => {
    // 检查是否超时
    if (Date.now() - startTime > timeout) {
      stopPolling()
      status.value = 'TIMEOUT'
      error.value = 'Task polling timed out'
      return
    }

    try {
      const res = await getVoiceTaskStatus(taskId)
      // 假设后端返回结构: { code: 200, data: { status: '...', resultAssetId: '...', errorMessage: '...' } }
      // 或者直接返回 data 对象，视 request.js 拦截器而定
      const task = res.data || res
      
      status.value = task.status
      
      if (task.status === 'COMPLETED') {
        result.value = task
        stopPolling()
      } else if (task.status === 'FAILED') {
        error.value = task.errorMessage || 'Task failed'
        stopPolling()
      }
      // PENDING, PROCESSING 继续轮询
      
    } catch (err) {
      console.error('Polling error:', err)
      // 连续错误处理? 暂时视为一次失败不停止，或者停止?
      // 通常网络抖动不应该立即停止，但如果是404等错误可能需要停止
      // 这里简单处理：如果API调用报错，停止轮询并报错
      stopPolling()
      status.value = 'FAILED'
      error.value = err.message || 'Network error'
    }
  }

  const startPolling = async (taskId) => {
    if (!taskId) {
      console.error('startPolling: taskId is required')
      error.value = 'Task ID is missing'
      return
    }
    // 重置状态
    stopPolling()
    isPolling.value = true
    status.value = 'PENDING'
    result.value = null
    error.value = null
    startTime = Date.now()
    
    // 立即执行一次
    await checkStatus(taskId)
    
    // 开启定时器
    timer = setInterval(() => {
      checkStatus(taskId)
    }, interval)
  }

  return {
    isPolling,
    status,
    result,
    error,
    startPolling,
    stopPolling
  }
}
