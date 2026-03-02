<template>
  <div class="terms-container">
    <div class="content-wrapper">
      <h1>{{ t('terms.title') }}</h1>
      <p class="update-date">{{ t('terms.updateDate') }}</p>

      <p v-html="t('terms.intro')"></p>

      <div class="highlight-box">
        <span v-html="t('terms.importantNotice')"></span>
      </div>

      <section v-for="(section, index) in sections" :key="index" class="terms-section">
        <h2>{{ t(`terms.sections.${section}.title`) }}</h2>
        <div v-if="hasContent(section)">
             <p v-html="t(`terms.sections.${section}.content`)" :class="{ 'highlight-box': section === 'refund' }"></p>
        </div>
        <ul v-if="hasList(section)">
          <li v-for="(item, idx) in tm(`terms.sections.${section}.list`)" :key="idx" v-html="item"></li>
        </ul>
      </section>

      <div class="contact-section">
        <h2>{{ t('terms.contact.title') }}</h2>
        <p>{{ t('terms.contact.intro') }}</p>
        <p>
          <strong>{{ t('terms.contact.emailLabel') }}: </strong>
          <a href="mailto:support@magicvoice.online">support@magicvoice.online</a>
        </p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useI18n } from 'vue-i18n'

const { t, tm } = useI18n()

const sections = [
  'communications',
  'purchases',
  'trial',
  'refund',
  'accounts',
  'prohibited',
  'intellectual',
  'disclaimer',
  'termination'
]

const hasContent = (section) => {
    // 检查是否存在 content 键
    const key = `terms.sections.${section}.content`;
    return !!t(key) && t(key) !== key;
}

const hasList = (section) => {
  const list = tm(`terms.sections.${section}.list`)
  return Array.isArray(list) && list.length > 0
}
</script>

<style scoped>
.terms-container {
  padding: 40px 20px;
  background-color: #f4f7f9; /* 保持与 gg.html 一致的背景色 */
  min-height: 100vh;
}

.content-wrapper {
  background-color: #fff;
  padding: 40px;
  border-radius: 8px;
  box-shadow: 0 4px 15px rgba(0,0,0,0.08);
  max-width: 800px;
  margin: 0 auto;
}

h1 {
  color: #2c3e50;
  border-bottom: 2px solid #eee;
  padding-bottom: 15px;
  text-align: center;
  margin-bottom: 20px;
}

h2 {
  color: #2980b9;
  margin-top: 35px;
  margin-bottom: 15px;
  border-left: 5px solid #2980b9;
  padding-left: 15px;
  font-size: 1.4em;
}

p, li {
  margin-bottom: 12px;
  text-align: justify;
  line-height: 1.6;
  color: #333;
}

ul {
  padding-left: 20px;
  margin-bottom: 15px;
}

.update-date {
  text-align: center;
  color: #95a5a6;
  font-size: 0.9em;
  margin-bottom: 40px;
}

.highlight-box {
  background-color: #fff9db;
  padding: 15px;
  border: 1px dashed #f1c40f;
  border-radius: 5px;
  margin: 20px 0;
}

.contact-section {
  background-color: #f8f9fa;
  padding: 25px;
  border-radius: 8px;
  margin-top: 50px;
  border: 1px solid #e9ecef;
}

a { color: #3498db; text-decoration: none; }
a:hover { text-decoration: underline; }

@media (max-width: 600px) {
  .terms-container {
    padding: 0;
    background-color: #fff;
  }
  
  .content-wrapper {
    padding: 15px;
    border-radius: 0;
    box-shadow: none;
    max-width: 100%;
  }
}
</style>
