import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getTasks, cancelTask, deleteTask } from '@/api/task'

export const useTaskStore = defineStore('task', () => {
  // 状态
  const tasks = ref([])
  const loading = ref(false)
  const total = ref(0)
  const currentPage = ref(1)
  const pageSize = ref(10)

  // 计算属性 - 按状态分类的任务 (用于前端过滤，增强兼容性)
  const pendingTasks = computed(() => 
    tasks.value.filter(task => ['pending', 'PENDING'].includes(task.status))
  )
  
  const runningTasks = computed(() => 
    tasks.value.filter(task => ['running', 'PENDING'].includes(task.status))
  )
  
  const completedTasks = computed(() => 
    tasks.value.filter(task => ['completed', 'COMPLETED'].includes(task.status))
  )
  
  const failedTasks = computed(() => 
    tasks.value.filter(task => ['failed', 'FAILED'].includes(task.status))
  )

  // 获取任务列表
  const fetchTasks = async (params = {}) => {
    loading.value = true
    try {
      const response = await getTasks({
        page: currentPage.value,
        size: pageSize.value,
        ...params
      })
      
      // 严格按照 {"total": number, "items": []} 结构解析
      if (response && typeof response.total === 'number' && Array.isArray(response.items)) {
        tasks.value = response.items
        total.value = response.total
      } else if (response && response.data && typeof response.data.total === 'number' && Array.isArray(response.data.items)) {
        // 兼容包装在 data 中的情况
        tasks.value = response.data.items
        total.value = response.data.total
      } else if (Array.isArray(response)) {
        // 兼容旧的列表返回
        tasks.value = response
        total.value = response.length
      } else {
        tasks.value = []
        total.value = 0
      }
    } catch (error) {
      console.error('获取任务列表失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  // 添加任务
  const addTask = (task) => {
    tasks.value.unshift(task)
  }

  // 更新任务
  const updateTask = (taskId, updates) => {
    const index = tasks.value.findIndex(t => t.id === taskId)
    if (index !== -1) {
      tasks.value[index] = { ...tasks.value[index], ...updates }
    }
  }

  // 删除任务
  const removeTask = (taskId) => {
    const index = tasks.value.findIndex(t => t.id === taskId)
    if (index !== -1) {
      tasks.value.splice(index, 1)
    }
  }

  // 取消任务
  const cancelTaskById = async (taskId) => {
    try {
      await cancelTask(taskId)
      updateTask(taskId, { status: 'CANCELLED' })
      return true
    } catch (error) {
      console.error('取消任务失败:', error)
      throw error
    }
  }

  // 删除任务（API调用）
  const deleteTaskById = async (taskId) => {
    try {
      await deleteTask(taskId)
      removeTask(taskId)
      return true
    } catch (error) {
      console.error('删除任务失败:', error)
      throw error
    }
  }

  // 清空所有任务
  const clearAllTasks = () => {
    tasks.value = []
    total.value = 0
  }

  return {
    // 状态
    tasks,
    loading,
    total,
    currentPage,
    pageSize,
    // 计算属性
    pendingTasks,
    runningTasks,
    completedTasks,
    failedTasks,
    // 方法
    fetchTasks,
    addTask,
    updateTask,
    removeTask,
    cancelTaskById,
    deleteTaskById,
    clearAllTasks
  }
})
