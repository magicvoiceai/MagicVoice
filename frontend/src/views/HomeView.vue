<template>
  <div class="home">
    <!-- 推广栏 -->
    <div v-if="!authStore.isLoggedIn" class="promotion-banner">
      <div class="promotion-content">
        <span class="promotion-icon">🎁</span>
        <span class="promotion-text">{{ t('home.promotion') }}</span>
        <router-link to="/login" class="promotion-link">{{ t('nav.login') }}</router-link>
      </div>
    </div>

    <div class="hero">
      <h1 class="hero-title">{{ t('home.title') }}</h1>
      <p class="hero-subtitle">{{ t('home.subtitle') }}</p>
    </div>

    <div class="introduction">
      <p>{{ t('home.description') }}</p>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { useHead } from '@unhead/vue'
import { useAuthStore } from '@/stores/auth'

const { t } = useI18n()
const authStore = useAuthStore()

useHead({
  // 使用更具描述性的首页标题，有利于 SEO
  title: computed(() => t('home.subtitle') || 'AI Voice Generator & Text to Speech'),
  meta: [
    {
      name: 'description',
      content: computed(() => t('home.description'))
    }
  ]
})
</script>

<style scoped>
.home {
  padding: 40px 20px 60px;
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  /* justify-content: center; */
  min-height: calc(100vh - 240px);
}

.promotion-banner {
  background: linear-gradient(90deg, #409EFF, #67C23A);
  border-radius: 12px;
  padding: 16px 24px;
  margin-bottom: 40px;
  color: white;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.2);
  animation: fadeInDown 0.5s ease-out;
}

.promotion-content {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  flex-wrap: wrap;
}

.promotion-icon {
  font-size: 24px;
}

.promotion-text {
  font-size: 18px;
  font-weight: 500;
  letter-spacing: 0.5px;
}

.promotion-link {
  background: white;
  color: #409EFF;
  padding: 6px 20px;
  border-radius: 20px;
  text-decoration: none;
  font-weight: 600;
  font-size: 14px;
  transition: all 0.3s ease;
  margin-left: 8px;
}

.promotion-link:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
  background: #f0f7ff;
}

@keyframes fadeInDown {
  from {
    opacity: 0;
    transform: translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.hero {
  text-align: center;
  margin-bottom: 40px;
}

.hero-title {
  font-size: 56px;
  font-weight: 700;
  color: var(--el-text-color-primary);
  margin-bottom: 20px;
  background: linear-gradient(120deg, #409EFF, #a0cfff);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.hero-subtitle {
  font-size: 24px;
  color: var(--el-text-color-secondary);
  font-weight: 300;
}

.introduction {
  max-width: 800px;
  margin: 0 auto;
  text-align: center;
}

.introduction p {
  font-size: 18px;
  line-height: 1.8;
  color: var(--el-text-color-regular);
  text-align: justify;
  text-justify: inter-ideograph;
}
</style>
