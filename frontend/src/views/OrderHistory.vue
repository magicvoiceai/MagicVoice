<template>
  <div class="order-history-container">
    <el-card class="main-card">
      <template #header>
        <div class="card-header">
          <h2>{{ t('userProfile.tabs.orderHistory') }}</h2>
          <el-button 
            type="primary" 
            size="small" 
            @click="fetchOrders"
            :loading="loading"
          >
            <el-icon><refresh /></el-icon>
            {{ t('taskManager.refresh') }}
          </el-button>
        </div>
      </template>

      <el-table 
        :data="orders" 
        :loading="loading"
        stripe
        style="width: 100%"
      >
        <el-table-column type="index" :index="indexMethod" :label="t('common.index')" width="80" />
        <el-table-column prop="creemOrderId" :label="t('userProfile.orderHistory.creemOrderId')" width="280" show-overflow-tooltip />
        <el-table-column prop="amount" :label="t('userProfile.orderHistory.amount')" width="120">
          <template #default="{ row }">
            <!-- Amount is in cents -->
            {{ formatAmount(row.amount, row.currency) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" :label="t('userProfile.orderHistory.status')" width="120">
          <template #default="{ row }">
            <el-tag :type="getOrderStatusType(row.status)" size="small">
              {{ getOrderStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" :label="t('userProfile.orderHistory.createdAt')" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
        <!-- The doc example shows createdAt and updatedAt. 'paidAt' in locale might map to createdAt for now or we check if there's a specific paid time -->
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="limit"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchOrders"
          @current-change="fetchOrders"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import { getOrders } from '@/api/user'

const { t } = useI18n()

const orders = ref([])
const loading = ref(false)
const page = ref(1)
const limit = ref(20)
const total = ref(0)

const fetchOrders = async () => {
  try {
    loading.value = true
    const response = await getOrders({
      page: page.value,
      limit: limit.value
    })
    
    // The doc says response is { list: [], total: 100, page: 1, limit: 20 }
    // But sometimes axios interceptors might unwrap data.
    // Based on user.js, it returns request(...) result.
    // Let's assume standard response structure. 
    // If request interceptor returns res directly (res = response.data), then we access properties directly.
    
    if (response.list) {
        orders.value = response.list
        total.value = response.total
    } else if (response.data && response.data.list) {
        orders.value = response.data.list
        total.value = response.data.total
    } else {
        orders.value = []
        total.value = 0
    }

  } catch (error) {
    console.error('Failed to fetch orders:', error)
    ElMessage.error(t('userProfile.messages.fetchOrdersFailed'))
  } finally {
    loading.value = false
  }
}

const formatAmount = (amount, currency) => {
    if (amount == null) return '-'
    // Amount is in cents
    const value = amount / 100
    return new Intl.NumberFormat('en-US', { style: 'currency', currency: currency || 'USD' }).format(value)
}

const formatDate = (date) => {
  if (!date) return '-'
  // 如果日期字符串不包含时区信息，则追加 Z 以作为 UTC 处理
  let dateStr = date
  if (typeof date === 'string' && !/Z|[+-]\d{2}:?\d{2}$/.test(date)) {
    dateStr = date.includes('T') ? date + 'Z' : date.replace(' ', 'T') + 'Z'
  }
  return new Date(dateStr).toLocaleString()
}

const getOrderStatusType = (status) => {
  const map = {
    'PENDING': 'warning',
    'PAID': 'success',
    'FAILED': 'danger',
    'EXPIRED': 'info'
  }
  return map[status] || 'info'
}

const getOrderStatusText = (status) => {
  // We need to ensure we have translations for these uppercase statuses if they differ from lowercase
  // The locale file has lowercase keys: pending, paid, etc.
  const lowerStatus = status?.toLowerCase()
  return t(`userProfile.orderStatus.${lowerStatus}`) || status
}

// 计算序号
const indexMethod = (index) => {
  return (page.value - 1) * limit.value + index + 1
}

onMounted(() => {
  fetchOrders()
})
</script>

<style scoped>
.order-history-container {
  padding: 20px 40px;
  max-width: 1300px;
  margin: 0 auto;
  min-height: calc(100vh - 240px); /* 确保内容不足时页脚在底部 */
}

.main-card {
  /* min-height: 500px; */
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
