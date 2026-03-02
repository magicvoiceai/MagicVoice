<template>
  <div class="user-profile-container">
    <el-card class="main-card">
      <template #header>
        <div class="card-header">
          <h2>{{ t('userProfile.title') }}</h2>
        </div>
      </template>

      <el-tabs v-model="activeTab" class="profile-tabs" @tab-change="handleTabChange">
        <!-- 基本信息和信用点 -->
        <el-tab-pane :label="t('userProfile.tabs.info')" name="info">
          <el-row :gutter="20">
            <!-- 用户基本信息 -->
            <el-col :xs="24" :sm="12" :md="12">
              <el-card class="info-card">
                <template #header>
                  <div class="card-subheader">
                    <el-icon><user /></el-icon>
                    {{ t('userProfile.userInfo.title') }}
                  </div>
                </template>
                <div class="user-info-content">
                  <el-descriptions :column="1" border>
                    <el-descriptions-item :label="t('userProfile.userInfo.username')">
                      {{ currentUser?.username || '-' }}
                    </el-descriptions-item>
                    <el-descriptions-item :label="t('userProfile.userInfo.email')">
                      {{ currentUser?.email || '-' }}
                    </el-descriptions-item>
                    <el-descriptions-item :label="t('userProfile.userInfo.registerDate')">
                      {{ formatDate(currentUser?.createdAt) || '-' }}
                    </el-descriptions-item>
                  </el-descriptions>
                </div>
              </el-card>
            </el-col>

            <!-- 当前信用点 -->
            <el-col :xs="24" :sm="12" :md="12">
              <el-card class="credit-card">
                <template #header>
                  <div class="card-subheader">
                    <el-icon><coin /></el-icon>
                    {{ t('userProfile.points.title') }}
                  </div>
                </template>
                <div class="credit-content">
                  <div class="credit-value">
                    <span class="credit-number">{{ creditInfo.current || 0 }}</span>
                    <span class="credit-unit">{{ t('userProfile.points.unit') }}</span>
                    <el-button 
                      type="primary" 
                      link
                      class="recharge-btn"
                      @click="$router.push('/recharge')"
                    >
                      {{ t('userProfile.points.recharge') }}
                    </el-button>
                  </div>
                  <div class="credit-detail">
                    <el-row :gutter="10">
                      <el-col :span="12">
                        <div class="detail-item">
                          <div class="detail-label">{{ t('userProfile.points.totalEarned') }}</div>
                          <div class="detail-value success">{{ creditInfo.totalEarned || 0 }}</div>
                        </div>
                      </el-col>
                      <el-col :span="12">
                        <div class="detail-item">
                          <div class="detail-label">{{ t('userProfile.points.totalUsed') }}</div>
                          <div class="detail-value warning">{{ creditInfo.totalUsed || 0 }}</div>
                        </div>
                      </el-col>
                    </el-row>
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </el-tab-pane>

        <!-- 信用点使用记录 -->
        <el-tab-pane :label="t('userProfile.tabs.pointsHistory')" name="creditHistory">
          <el-table 
            :data="creditHistory" 
            :loading="creditLoading"
            stripe
            style="width: 100%"
          >
            <el-table-column type="index" :index="indexMethod" :label="t('common.index') || '序号'" width="80" />
            <el-table-column :label="t('userProfile.pointsHistory.type')" width="100">
              <template #default="{ row }">
                <el-tag :type="row.changeAmount > 0 ? 'success' : 'danger'" size="small">
                  {{ row.changeAmount > 0 ? t('userProfile.pointsHistory.earn') : t('userProfile.pointsHistory.use') }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column :label="t('userProfile.pointsHistory.amount')" width="100">
              <template #default="{ row }">
                <span :class="row.changeAmount > 0 ? 'text-success' : 'text-danger'">
                  {{ row.changeAmount > 0 ? '+' : '' }}{{ row.changeAmount }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="balanceAfter" :label="t('userProfile.pointsHistory.balanceAfter')" width="120" />
            <el-table-column prop="reason" :label="t('userProfile.pointsHistory.description')" />
            <el-table-column prop="createdAt" :label="t('userProfile.pointsHistory.createdAt')" width="180">
              <template #default="{ row }">
                {{ formatDate(row.createdAt) }}
              </template>
            </el-table-column>
          </el-table>
          
          <div class="pagination-container">
            <el-pagination
              v-model:current-page="creditPage"
              v-model:page-size="creditPageSize"
              :page-sizes="[10, 20, 50, 100]"
              :total="creditTotal"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="fetchCreditHistory"
              @current-change="fetchCreditHistory"
            />
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { User, Coin } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import { getUserCredits, getCreditHistory } from '@/api/user'

const { t } = useI18n()
const authStore = useAuthStore()

const activeTab = ref('info')
const currentUser = computed(() => authStore.user)

// 信用点相关
const creditInfo = ref({ current: 0, totalEarned: 0, totalUsed: 0 })
const creditHistory = ref([])
const creditLoading = ref(false)
const creditPage = ref(1)
const creditPageSize = ref(10)
const creditTotal = ref(0)

// 初始化
onMounted(async () => {
  // 获取最新用户信息
  authStore.fetchUserProfile().catch(err => {
    console.error('更新用户信息失败:', err)
  })
  await fetchUserCredits()
})

// 获取用户信用点信息
const fetchUserCredits = async () => {
  try {
    const response = await getUserCredits()
    // 后端返回结构为 { credits: 600 }，直接使用 response
    creditInfo.value = {
      current: response.credits || 0,
      totalEarned: response.totalEarned || 0,
      totalUsed: response.totalUsed || 0
    }
  } catch (error) {
    console.error('获取信用点信息失败:', error)
    ElMessage.error(t('userProfile.messages.fetchPointsFailed'))
  }
}

// 获取信用点历史
const fetchCreditHistory = async () => {
  try {
    creditLoading.value = true
    const response = await getCreditHistory({
      page: creditPage.value,
      pageSize: creditPageSize.value
    })
    
    // 适配后端 /api/user/credits/logs 的返回结构
    if (response && response.logs) {
      creditHistory.value = response.logs || []
      creditTotal.value = response.total || 0
    } else if (response && response.data) {
      // 备选兼容旧结构
      creditHistory.value = response.data.list || []
      creditTotal.value = response.data.total || 0
    }
  } catch (error) {
    console.error('获取信用点历史失败:', error)
    ElMessage.error(t('userProfile.messages.fetchHistoryFailed'))
  } finally {
    creditLoading.value = false
  }
}

// 格式化日期
const formatDate = (date) => {
  if (!date) return ''
  // 如果日期字符串不包含时区信息，则追加 Z 以作为 UTC 处理
  let dateStr = date
  if (typeof date === 'string' && !/Z|[+-]\d{2}:?\d{2}$/.test(date)) {
    dateStr = date.includes('T') ? date + 'Z' : date.replace(' ', 'T') + 'Z'
  }
  const d = new Date(dateStr)
  return d.toLocaleString(undefined, {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

// 监听标签页切换
const handleTabChange = async (tabName) => {
  if (tabName === 'creditHistory' && creditHistory.value.length === 0) {
    await fetchCreditHistory()
  }
}

// 计算序号
const indexMethod = (index) => {
  return (creditPage.value - 1) * creditPageSize.value + index + 1
}
</script>

<style scoped>
.user-profile-container {
  padding: 20px 40px;
  max-width: 1300px;
  margin: 0 auto;
  min-height: calc(100vh - 240px); /* 确保内容不足时页脚在底部 */
}

.main-card {
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  min-height: 500px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  margin: 0;
  color: var(--el-text-color-primary);
}

.profile-tabs {
  margin-top: 20px;
}

.card-subheader {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
}

.info-card,
.credit-card {
  margin-bottom: 20px;
}

.credit-content {
  text-align: center;
  padding: 30px 20px;
}

.credit-value {
  margin-bottom: 30px;
}

.credit-number {
  font-size: 48px;
  font-weight: bold;
  color: var(--el-color-primary);
}

.credit-unit {
  font-size: 20px;
  color: var(--el-text-color-secondary);
  margin-left: 5px;
}

.recharge-btn {
  font-size: 16px;
  margin-left: 15px;
  vertical-align: bottom;
  margin-bottom: 8px;
}

.credit-detail {
  border-top: 1px solid var(--el-border-color);
  padding-top: 20px;
}

.detail-item {
  padding: 10px;
}

.detail-label {
  font-size: 14px;
  color: var(--el-text-color-secondary);
  margin-bottom: 8px;
}

.detail-value {
  font-size: 24px;
  font-weight: bold;
}

.detail-value.success {
  color: #67c23a;
}

.detail-value.warning {
  color: #e6a23c;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.text-success {
  color: #67c23a;
}

.text-danger {
  color: #f56c6c;
}

:deep(.el-tabs__content) {
  min-height: 400px;
}

:deep(.el-table) {
  margin-top: 10px;
}

:deep(.el-descriptions) {
  margin-top: 10px;
}

@media (max-width: 768px) {
  .user-profile-container {
    padding: 20px 15px;
  }

  .credit-number {
    font-size: 36px;
  }
  
  .credit-unit {
    font-size: 16px;
  }
}
</style>
