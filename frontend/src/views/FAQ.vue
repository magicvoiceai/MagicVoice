<template>
  <div class="faq-container">
    <div class="faq-header">
      <h1 class="faq-title">{{ t('faq.title') }}</h1>
      <p class="faq-subtitle">{{ t('faq.subtitle') }}</p>
    </div>

    <div class="faq-content">
      <div v-for="(item, index) in questions" :key="index" class="faq-item">
        <div class="faq-question-wrap">
          <div class="faq-number">{{ index + 1 }}</div>
          <h3 class="faq-question">{{ item.q }}</h3>
        </div>
        <div class="faq-answer-wrap">
          <p class="faq-answer" v-html="formatAnswer(item.a)"></p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useI18n } from 'vue-i18n'

const { t, tm, rt } = useI18n()

const questions = computed(() => {
  const qList = tm('faq.questions')
  return qList.map(item => ({
    q: rt(item.q),
    a: rt(item.a)
  }))
})

const formatAnswer = (text) => {
  // 处理邮箱链接
  text = text.replace(/([a-zA-Z0-9._-]+@[a-zA-Z0-9._-]+\.[a-zA-Z0-9._-]+)/g, '<a href="mailto:$1" class="faq-link">$1</a>')
  // 处理普通链接 (https://...)
  text = text.replace(/(https?:\/\/[^\s\)]+)/g, '<a href="$1" target="_blank" class="faq-link">$1</a>')
  return text
}
</script>

<style scoped>
.faq-container {
  max-width: 900px;
  margin: 0 auto;
  padding: 60px 20px;
  min-height: 80vh;
}

.faq-header {
  text-align: center;
  margin-bottom: 60px;
}

.faq-title {
  font-size: 32px;
  font-weight: 700;
  color: #000;
  margin-bottom: 16px;
}

.faq-subtitle {
  font-size: 16px;
  color: #666;
  font-weight: 500;
}

.faq-content {
  display: flex;
  flex-direction: column;
  gap: 40px;
}

.faq-item {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.faq-question-wrap {
  display: flex;
  align-items: flex-start;
  gap: 16px;
}

.faq-number {
  background-color: #000;
  color: #fff;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 600;
  flex-shrink: 0;
  margin-top: 2px;
}

.faq-question {
  font-size: 18px;
  font-weight: 700;
  color: #000;
  margin: 0;
  line-height: 1.4;
}

.faq-answer-wrap {
  padding-left: 44px;
}

.faq-answer {
  font-size: 15px;
  color: #333;
  line-height: 1.6;
  margin: 0;
  white-space: pre-wrap;
}

:deep(.faq-link) {
  color: #409eff;
  text-decoration: none;
  word-break: break-all;
}

:deep(.faq-link:hover) {
  text-decoration: underline;
}

@media (max-width: 768px) {
  .faq-container {
    padding: 40px 15px;
  }
  
  .faq-title {
    font-size: 24px;
  }
  
  .faq-header {
    margin-bottom: 40px;
  }
  
  .faq-content {
    gap: 30px;
  }
  
  .faq-question {
    font-size: 16px;
  }
  
  .faq-answer {
    font-size: 14px;
  }
}
</style>
