<template>
  <div class="recharge-container">
    <div class="header">
      <h1>{{ t('recharge.title') }}</h1>
      <p class="subtitle">{{ t('recharge.subtitle') }}</p>
      <div class="vip-tip">
        <el-icon><info-filled /></el-icon>
        {{ t('recharge.vipTip') }}
      </div>
    </div>

    <!-- Current Credits Display -->
    <el-card class="current-credits-card">
      <div class="credits-info">
        <span class="label">{{ t('recharge.currentCredits') }}:</span>
        <span class="value">{{ currentCredits }}</span>
        <span class="unit">{{ t('userProfile.points.unit') }}</span>
      </div>
    </el-card>

    <div class="plans-container">
      <el-row :gutter="40" justify="center" align="middle">
        <el-col :xs="24" :sm="8" :md="8" v-for="plan in plans" :key="plan.id">
          <el-card 
            class="plan-card" 
            :class="{ 'featured': plan.isFeatured }"
            shadow="hover"
          >
            <div class="plan-header">
              <h3 class="plan-name">{{ t(plan.nameKey) }}</h3>
              <div class="plan-price">${{ plan.price }}</div>
            </div>
            
            <div class="plan-credits">
              <div class="credits-amount">{{ plan.credits }}</div>
              <div class="credits-label">{{ t('userProfile.points.unit') }}</div>
            </div>
            
            <div class="plan-desc">
              {{ t('recharge.paymentDesc', { amount: plan.price, credits: plan.credits }) }}
            </div>
            
            <div class="plan-action">
              <el-button 
                type="primary" 
                class="buy-btn" 
                :loading="loading === plan.id"
                @click="handleBuy(plan)"
              >
                {{ t('recharge.buy') }}
              </el-button>
            </div>
            
            <div v-if="plan.isFeatured" class="featured-badge">
              {{ t('recharge.bestValue') }}
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { InfoFilled } from '@element-plus/icons-vue'
import { getUserCredits } from '@/api/user'
import { createCheckoutSession } from '@/api/payment'

const { t } = useI18n()

const currentCredits = ref(0)
const loading = ref(null)

const plans = [
  {
    id: import.meta.env.VITE_CREEM_PRODUCT_BASIC,
    nameKey: 'recharge.plans.basic',
    price: 2.99,
    credits: 3000,
    isFeatured: false
  },
  {
    id: import.meta.env.VITE_CREEM_PRODUCT_STANDARD,
    nameKey: 'recharge.plans.standard',
    price: 4.99,
    credits: 6000,
    isFeatured: true
  },
  {
    id: import.meta.env.VITE_CREEM_PRODUCT_PREMIUM,
    nameKey: 'recharge.plans.premium',
    price: 6.99,
    credits: 10000,
    isFeatured: false
  }
]

onMounted(async () => {
  await fetchCredits()
})

const fetchCredits = async () => {
  try {
    const res = await getUserCredits()
    currentCredits.value = res.credits || 0
  } catch (error) {
    console.error('Failed to fetch credits', error)
  }
}

const handleBuy = async (plan) => {
  if (!plan.id) {
    ElMessage.error(t('recharge.invalidProduct'))
    return
  }

  loading.value = plan.id
  try {
    const res = await createCheckoutSession({
      productId: plan.id,
      successUrl: window.location.origin + '/payment/success'
    })

    if (res.checkout_url) {
      window.location.href = res.checkout_url
    } else {
      throw new Error('No checkout URL returned')
    }
  } catch (error) {
    console.error('Purchase failed', error)
    ElMessage.error(t('recharge.failed'))
  } finally {
    loading.value = null
  }
}
</script>

<style scoped>
.recharge-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px 20px;
}

.header {
  text-align: center;
  margin-bottom: 40px;
}

.header h1 {
  font-size: 32px;
  margin-bottom: 10px;
  color: var(--el-text-color-primary);
}

.subtitle {
  font-size: 18px;
  color: var(--el-text-color-secondary);
}

.vip-tip {
  margin-top: 15px;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  color: #e6a23c;
  font-size: 14px;
  background-color: #fdf6ec;
  padding: 8px 16px;
  border-radius: 4px;
}

.current-credits-card {
  max-width: 400px;
  margin: 0 auto 50px;
  text-align: center;
  border-radius: 12px;
}

.credits-info {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
}

.credits-info .label {
  font-size: 16px;
  color: var(--el-text-color-regular);
}

.credits-info .value {
  font-size: 36px;
  font-weight: bold;
  color: var(--el-color-primary);
}

.credits-info .unit {
  font-size: 16px;
  color: var(--el-text-color-secondary);
  align-self: flex-end;
  margin-bottom: 6px;
}

.plans-container {
  padding: 20px 0;
}

.plan-card {
  height: 100%;
  display: flex;
  flex-direction: column;
  position: relative;
  transition: transform 0.3s, box-shadow 0.3s;
  border-radius: 16px;
  overflow: visible;
  border: 1px solid var(--el-border-color-lighter);
}

.plan-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

.plan-card.featured {
  border: 2px solid var(--el-color-primary);
  transform: scale(1.05);
  z-index: 10;
  box-shadow: 0 8px 24px rgba(var(--el-color-primary-rgb), 0.15);
}

.plan-card.featured:hover {
  transform: scale(1.05) translateY(-5px);
  box-shadow: 0 12px 28px rgba(var(--el-color-primary-rgb), 0.2);
}

.plan-header {
  text-align: center;
  padding: 20px 0;
  border-bottom: 1px solid var(--el-border-color-lighter);
}

.plan-name {
  font-size: 20px;
  margin: 0 0 10px;
  color: var(--el-text-color-regular);
}

.plan-price {
  font-size: 36px;
  font-weight: bold;
  color: var(--el-text-color-primary);
}

.plan-credits {
  text-align: center;
  padding: 30px 0;
}

.credits-amount {
  font-size: 48px;
  font-weight: 800;
  color: var(--el-color-primary);
  line-height: 1;
}

.credits-label {
  font-size: 16px;
  color: var(--el-text-color-secondary);
  margin-top: 5px;
}

.plan-desc {
  text-align: center;
  color: var(--el-text-color-secondary);
  margin-bottom: 30px;
  padding: 0 20px;
  font-size: 14px;
}

.plan-action {
  text-align: center;
  padding-bottom: 30px;
  margin-top: auto;
}

.buy-btn {
  width: 80%;
  height: 44px;
  font-size: 16px;
  border-radius: 22px;
}

.featured-badge {
  position: absolute;
  top: -15px;
  left: 50%;
  transform: translateX(-50%);
  background-color: var(--el-color-primary);
  color: white;
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: bold;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
  white-space: nowrap;
}

@media (max-width: 768px) {
  .plan-card.featured {
    transform: none;
    margin: 25px 0;
  }
  
  .plan-card.featured:hover {
    transform: translateY(-5px);
  }
  
  .el-col {
    margin-bottom: 20px;
  }
}
</style>
