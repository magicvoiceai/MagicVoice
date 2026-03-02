<template>
  <div class="task-manager-container">
    <el-card class="main-card">
      <template #header>
        <div class="card-header">
          <h2>{{ t('taskManager.title') }}</h2>
          <el-button 
            type="primary" 
            size="small" 
            @click="refreshTasks"
            :loading="taskStore.loading"
          >
            <el-icon><refresh /></el-icon>
            {{ t('taskManager.refresh') }}
          </el-button>
        </div>
      </template>

      <el-tabs v-model="activeTab" class="task-tabs" @tab-change="handleTabChange">
        <!-- 全部任务 -->
        <el-tab-pane :label="t('taskManager.all')" name="all">
          <TaskList :tasks="taskStore.tasks" @refresh="refreshTasks" />
        </el-tab-pane>

        <!-- 运行中 -->
        <el-tab-pane :label="t('taskManager.status.running')" name="PENDING">
          <TaskList :tasks="taskStore.tasks" @refresh="refreshTasks" />
        </el-tab-pane>

        <!-- 已完成 -->
        <el-tab-pane :label="t('taskManager.status.completed')" name="COMPLETED">
          <TaskList :tasks="taskStore.tasks" @refresh="refreshTasks" />
        </el-tab-pane>

        <!-- 失败 -->
        <el-tab-pane :label="t('taskManager.status.failed')" name="FAILED">
          <TaskList :tasks="taskStore.tasks" @refresh="refreshTasks" />
        </el-tab-pane>
      </el-tabs>

      <!-- 分页器 -->
      <div class="pagination-container" v-if="taskStore.total > 0">
        <el-pagination
          v-model:current-page="taskStore.currentPage"
          v-model:page-size="taskStore.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="taskStore.total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { Refresh } from '@element-plus/icons-vue'
import { useTaskStore } from '@/stores/task'
import TaskList from '@/components/TaskList.vue'

const { t } = useI18n()
const taskStore = useTaskStore()

const activeTab = ref('all')

// 初始化
onMounted(async () => {
  await refreshTasks()
})

// 刷新任务列表
const refreshTasks = async () => {
  try {
    const params = {}
    // 只有当不是 "all" 的时候才传 status
    if (activeTab.value !== 'all') {
      params.status = activeTab.value
    }
    await taskStore.fetchTasks(params)
  } catch (error) {
    console.error('刷新任务列表失败:', error)
  }
}

// 标签页切换
const handleTabChange = () => {
  taskStore.currentPage = 1
  refreshTasks()
}

// 每页大小改变
const handleSizeChange = (val) => {
  taskStore.pageSize = val
  taskStore.currentPage = 1
  refreshTasks()
}

// 当前页改变
const handleCurrentChange = (val) => {
  taskStore.currentPage = val
  refreshTasks()
}
</script>

<style scoped>
.task-manager-container {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;
}

.main-card {
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  margin: 0;
  color: #333;
}

.task-tabs {
  margin-top: 20px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

:deep(.el-tabs__content) {
  min-height: 400px;
}

@media (max-width: 640px) {
  .task-manager-container {
    padding: 10px;
  }
  
  .card-header h2 {
    font-size: 18px;
  }
  
  /* 分页在移动端可能需要简化布局 */
  .pagination-container {
    justify-content: center;
  }
  
  :deep(.el-pagination__jump) {
    display: none;
  }
  
  :deep(.el-pagination__sizes) {
    display: none;
  }
}
</style>
