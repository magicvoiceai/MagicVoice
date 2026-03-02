<template>
  <div class="payment-success-container">
    <el-card class="success-card">
      <div class="content">
        <el-icon class="success-icon"><SuccessFilled /></el-icon>
        <h1>{{ t('payment.success.title') }}</h1>
        <p class="description">{{ t('payment.success.description') }}</p>

        <div v-if="checking" class="status-check">
          <el-icon class="is-loading"><Loading /></el-icon>
          <span>{{ t('payment.success.checking') }}</span>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { SuccessFilled, Loading } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'

const { t } = useI18n()
const authStore = useAuthStore()
const checking = ref(true)

onMounted(async () => {
  // 延迟几秒刷新用户信息，以便等待 webhook 处理完成
  setTimeout(async () => {
    try {
      await authStore.fetchUserProfile()
    } catch (error) {
      console.error('Failed to update user info', error)
    } finally {
      checking.value = false
    }
  }, 3000)
})
</script>

<style scoped>
.payment-success-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: calc(100vh - 240px); /* 确保高度能撑开，让页脚触底 */
  padding: 40px 20px;
}

.success-card {
  max-width: 500px;
  width: 100%;
  text-align: center;
  padding: 40px 20px;
  border-radius: 16px;
}

.success-icon {
  font-size: 64px;
  color: var(--el-color-success);
  margin-bottom: 20px;
}

h1 {
  margin-bottom: 10px;
  color: var(--el-text-color-primary);
}

.description {
  color: var(--el-text-color-secondary);
  margin-bottom: 30px;
  font-size: 16px;
}

.status-check {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-bottom: 30px;
  color: var(--el-text-color-regular);
  background-color: var(--el-fill-color-light);
  padding: 10px;
  border-radius: 8px;
}

.actions {
  display: flex;
  justify-content: center;
}
</style>
