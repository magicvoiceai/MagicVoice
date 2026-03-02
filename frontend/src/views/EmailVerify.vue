<template>
  <div class="verify-container">
    <div class="verify-card">
      <div v-if="loading" class="loading-state">
        <el-icon class="loading-icon" :size="48">
          <Loading />
        </el-icon>
        <h2 class="verify-title">{{ t('emailVerify.verifying') }}</h2>
        <p class="verify-message">{{ t('emailVerify.pleaseWait') }}</p>
      </div>

      <div v-else-if="success" class="success-state">
        <el-icon class="success-icon" :size="64" color="#67C23A">
          <CircleCheck />
        </el-icon>
        <h2 class="verify-title">{{ t('emailVerify.success') }}</h2>
        <p class="verify-message">{{ t('emailVerify.redirecting') }}</p>
      </div>

      <div v-else class="error-state">
        <el-icon class="error-icon" :size="64" color="#F56C6C">
          <CircleClose />
        </el-icon>
        <h2 class="verify-title">{{ t('emailVerify.failed') }}</h2>
        <p class="verify-message">{{ errorMessage }}</p>
        <el-button type="primary" size="large" class="retry-btn" @click="goToLogin">
          {{ t('emailVerify.backToLogin') }}
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElNotification } from 'element-plus'
import { Loading, CircleCheck, CircleClose } from '@element-plus/icons-vue'
import { verifyEmailToken } from '@/api/auth'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const route = useRoute()
const { t } = useI18n()
const authStore = useAuthStore()

const loading = ref(true)
const success = ref(false)
const errorMessage = ref('')

onMounted(async () => {
  await verifyToken()
})

const verifyToken = async () => {
  try {
    const token = route.query.token
    if (!token) {
      throw new Error('Token missing')
    }

    // 调用后端验证接口
    const res = await verifyEmailToken(token)

    // 设置用户信息
    authStore.setUser({
      username: res.username,
      email: res.email
    })

    if (res.isNewUser) {
      ElNotification({
        title: t('common.tips'),
        message: t('login.newUserWelcome'),
        type: 'success',
        duration: 5000
      })
    }

    success.value = true
    ElMessage.success(`${t('emailVerify.success')} - ${res.username}`)

    // 延迟跳转到首页
    setTimeout(() => {
      router.push('/')
    }, 1500)
  } catch (error) {
    console.error('邮件验证失败:', error)
    loading.value = false
    errorMessage.value = error.message || t('emailVerify.invalidOrExpired')
  }
}

const goToLogin = () => {
  router.push('/login')
}
</script>

<style scoped>
.verify-container {
  min-height: 100vh;
  background-color: var(--el-bg-color);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.verify-card {
  background: var(--el-bg-color-overlay);
  border: 1px solid var(--el-border-color);
  border-radius: 8px;
  padding: 60px 40px;
  width: 100%;
  max-width: 480px;
  text-align: center;
}

.loading-icon {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

.verify-title {
  font-size: 28px;
  font-weight: 700;
  color: var(--el-text-color-primary);
  margin: 24px 0 12px 0;
}

.verify-message {
  font-size: 16px;
  color: var(--el-text-color-secondary);
  margin: 0 0 32px 0;
  line-height: 1.6;
}

.retry-btn {
  width: 100%;
  height: 44px;
  font-weight: 600;
  font-size: 16px;
}
</style>
